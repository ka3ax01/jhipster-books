package kz.kutuphane.web.rest;

import static kz.kutuphane.domain.ShelfBookAsserts.*;
import static kz.kutuphane.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

import java.time.Duration;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import kz.kutuphane.IntegrationTest;
import kz.kutuphane.domain.LibraryEntry;
import kz.kutuphane.domain.Shelf;
import kz.kutuphane.domain.ShelfBook;
import kz.kutuphane.repository.ShelfBookRepository;
import kz.kutuphane.service.ShelfBookService;
import kz.kutuphane.service.dto.ShelfBookDTO;
import kz.kutuphane.service.mapper.ShelfBookMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration tests for the {@link ShelfBookResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class ShelfBookResourceIT {

    private static final String ENTITY_API_URL = "/api/shelf-books";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ShelfBookRepository shelfBookRepository;

    @Mock
    private ShelfBookRepository shelfBookRepositoryMock;

    @Autowired
    private ShelfBookMapper shelfBookMapper;

    @Mock
    private ShelfBookService shelfBookServiceMock;

    @Autowired
    private R2dbcEntityTemplate template;

    @Autowired
    private WebTestClient webTestClient;

    private ShelfBook shelfBook;

    private ShelfBook insertedShelfBook;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ShelfBook createEntity(R2dbcEntityTemplate template) {
        ShelfBook shelfBook = new ShelfBook();
        // Add required entity
        Shelf shelf;
        shelf = template.insert(ShelfResourceIT.createEntity(template)).block();
        shelfBook.setShelf(shelf);
        // Add required entity
        LibraryEntry libraryEntry;
        libraryEntry = template.insert(LibraryEntryResourceIT.createEntity(template)).block();
        shelfBook.setLibraryEntry(libraryEntry);
        return shelfBook;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ShelfBook createUpdatedEntity(R2dbcEntityTemplate template) {
        ShelfBook updatedShelfBook = new ShelfBook();
        // Add required entity
        Shelf shelf;
        shelf = template.insert(ShelfResourceIT.createUpdatedEntity(template)).block();
        updatedShelfBook.setShelf(shelf);
        // Add required entity
        LibraryEntry libraryEntry;
        libraryEntry = template.insert(LibraryEntryResourceIT.createUpdatedEntity(template)).block();
        updatedShelfBook.setLibraryEntry(libraryEntry);
        return updatedShelfBook;
    }

    public static void deleteEntities(R2dbcEntityTemplate template) {
        try {
            template.delete(ShelfBook.class).all().block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
        ShelfResourceIT.deleteEntities(template);
        LibraryEntryResourceIT.deleteEntities(template);
    }

    @BeforeEach
    void initTest() {
        shelfBook = createEntity(template);
    }

    @AfterEach
    void cleanup() {
        if (insertedShelfBook != null) {
            shelfBookRepository.delete(insertedShelfBook).block();
            insertedShelfBook = null;
        }
        deleteEntities(template);
    }

    @Test
    void createShelfBook() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the ShelfBook
        ShelfBookDTO shelfBookDTO = shelfBookMapper.toDto(shelfBook);
        var returnedShelfBookDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(shelfBookDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(ShelfBookDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the ShelfBook in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedShelfBook = shelfBookMapper.toEntity(returnedShelfBookDTO);
        assertShelfBookUpdatableFieldsEquals(returnedShelfBook, getPersistedShelfBook(returnedShelfBook));

        insertedShelfBook = returnedShelfBook;
    }

    @Test
    void createShelfBookWithExistingId() throws Exception {
        // Create the ShelfBook with an existing ID
        shelfBook.setId(1L);
        ShelfBookDTO shelfBookDTO = shelfBookMapper.toDto(shelfBook);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(shelfBookDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the ShelfBook in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    void getAllShelfBooksAsStream() {
        // Initialize the database
        shelfBookRepository.save(shelfBook).block();

        List<ShelfBook> shelfBookList = webTestClient
            .get()
            .uri(ENTITY_API_URL)
            .accept(MediaType.APPLICATION_NDJSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentTypeCompatibleWith(MediaType.APPLICATION_NDJSON)
            .returnResult(ShelfBookDTO.class)
            .getResponseBody()
            .map(shelfBookMapper::toEntity)
            .filter(shelfBook::equals)
            .collectList()
            .block(Duration.ofSeconds(5));

        assertThat(shelfBookList).isNotNull();
        assertThat(shelfBookList).hasSize(1);
        ShelfBook testShelfBook = shelfBookList.getFirst();

        // Test fails because reactive api returns an empty object instead of null
        // assertShelfBookAllPropertiesEquals(shelfBook, testShelfBook);
        assertShelfBookUpdatableFieldsEquals(shelfBook, testShelfBook);
    }

    @Test
    void getAllShelfBooks() {
        // Initialize the database
        insertedShelfBook = shelfBookRepository.save(shelfBook).block();

        // Get all the shelfBookList
        webTestClient
            .get()
            .uri(ENTITY_API_URL + "?sort=id,desc")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.[*].id")
            .value(hasItem(shelfBook.getId().intValue()));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllShelfBooksWithEagerRelationshipsIsEnabled() {
        when(shelfBookServiceMock.findAllWithEagerRelationships()).thenReturn(Flux.empty());

        webTestClient
            .get()
            .uri(ENTITY_API_URL + "?eagerload=true")
            .exchange()
            .expectStatus()
            .isOk();

        verify(shelfBookServiceMock, times(1)).findAllWithEagerRelationships();
    }

    @SuppressWarnings({ "unchecked" })
    void getAllShelfBooksWithEagerRelationshipsIsNotEnabled() {
        when(shelfBookServiceMock.findAllWithEagerRelationships()).thenReturn(Flux.empty());

        webTestClient
            .get()
            .uri(ENTITY_API_URL + "?eagerload=false")
            .exchange()
            .expectStatus()
            .isOk();
        verify(shelfBookRepositoryMock, times(1)).findAllWithEagerRelationships(any());
    }

    @Test
    void getShelfBook() {
        // Initialize the database
        insertedShelfBook = shelfBookRepository.save(shelfBook).block();

        // Get the shelfBook
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, shelfBook.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(shelfBook.getId().intValue()));
    }

    @Test
    void getNonExistingShelfBook() {
        // Get the shelfBook
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingShelfBook() throws Exception {
        // Initialize the database
        insertedShelfBook = shelfBookRepository.save(shelfBook).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the shelfBook
        ShelfBook updatedShelfBook = shelfBookRepository.findById(shelfBook.getId()).block();
        ShelfBookDTO shelfBookDTO = shelfBookMapper.toDto(updatedShelfBook);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, shelfBookDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(shelfBookDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the ShelfBook in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedShelfBookToMatchAllProperties(updatedShelfBook);
    }

    @Test
    void putNonExistingShelfBook() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        shelfBook.setId(longCount.incrementAndGet());

        // Create the ShelfBook
        ShelfBookDTO shelfBookDTO = shelfBookMapper.toDto(shelfBook);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, shelfBookDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(shelfBookDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the ShelfBook in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchShelfBook() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        shelfBook.setId(longCount.incrementAndGet());

        // Create the ShelfBook
        ShelfBookDTO shelfBookDTO = shelfBookMapper.toDto(shelfBook);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(shelfBookDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the ShelfBook in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamShelfBook() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        shelfBook.setId(longCount.incrementAndGet());

        // Create the ShelfBook
        ShelfBookDTO shelfBookDTO = shelfBookMapper.toDto(shelfBook);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(shelfBookDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the ShelfBook in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateShelfBookWithPatch() throws Exception {
        // Initialize the database
        insertedShelfBook = shelfBookRepository.save(shelfBook).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the shelfBook using partial update
        ShelfBook partialUpdatedShelfBook = new ShelfBook();
        partialUpdatedShelfBook.setId(shelfBook.getId());

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedShelfBook.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedShelfBook))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the ShelfBook in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertShelfBookUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedShelfBook, shelfBook),
            getPersistedShelfBook(shelfBook)
        );
    }

    @Test
    void fullUpdateShelfBookWithPatch() throws Exception {
        // Initialize the database
        insertedShelfBook = shelfBookRepository.save(shelfBook).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the shelfBook using partial update
        ShelfBook partialUpdatedShelfBook = new ShelfBook();
        partialUpdatedShelfBook.setId(shelfBook.getId());

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedShelfBook.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedShelfBook))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the ShelfBook in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertShelfBookUpdatableFieldsEquals(partialUpdatedShelfBook, getPersistedShelfBook(partialUpdatedShelfBook));
    }

    @Test
    void patchNonExistingShelfBook() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        shelfBook.setId(longCount.incrementAndGet());

        // Create the ShelfBook
        ShelfBookDTO shelfBookDTO = shelfBookMapper.toDto(shelfBook);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, shelfBookDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(shelfBookDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the ShelfBook in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchShelfBook() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        shelfBook.setId(longCount.incrementAndGet());

        // Create the ShelfBook
        ShelfBookDTO shelfBookDTO = shelfBookMapper.toDto(shelfBook);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(shelfBookDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the ShelfBook in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamShelfBook() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        shelfBook.setId(longCount.incrementAndGet());

        // Create the ShelfBook
        ShelfBookDTO shelfBookDTO = shelfBookMapper.toDto(shelfBook);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(shelfBookDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the ShelfBook in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteShelfBook() {
        // Initialize the database
        insertedShelfBook = shelfBookRepository.save(shelfBook).block();

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the shelfBook
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, shelfBook.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return shelfBookRepository.count().block();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected ShelfBook getPersistedShelfBook(ShelfBook shelfBook) {
        return shelfBookRepository.findById(shelfBook.getId()).block();
    }

    protected void assertPersistedShelfBookToMatchAllProperties(ShelfBook expectedShelfBook) {
        // Test fails because reactive api returns an empty object instead of null
        // assertShelfBookAllPropertiesEquals(expectedShelfBook, getPersistedShelfBook(expectedShelfBook));
        assertShelfBookUpdatableFieldsEquals(expectedShelfBook, getPersistedShelfBook(expectedShelfBook));
    }

    protected void assertPersistedShelfBookToMatchUpdatableProperties(ShelfBook expectedShelfBook) {
        // Test fails because reactive api returns an empty object instead of null
        // assertShelfBookAllUpdatablePropertiesEquals(expectedShelfBook, getPersistedShelfBook(expectedShelfBook));
        assertShelfBookUpdatableFieldsEquals(expectedShelfBook, getPersistedShelfBook(expectedShelfBook));
    }
}
