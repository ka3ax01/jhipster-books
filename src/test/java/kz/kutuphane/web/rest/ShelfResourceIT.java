package kz.kutuphane.web.rest;

import static kz.kutuphane.domain.ShelfAsserts.*;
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
import kz.kutuphane.domain.Shelf;
import kz.kutuphane.domain.User;
import kz.kutuphane.repository.ShelfRepository;
import kz.kutuphane.repository.UserRepository;
import kz.kutuphane.service.ShelfService;
import kz.kutuphane.service.dto.ShelfDTO;
import kz.kutuphane.service.mapper.ShelfMapper;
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
 * Integration tests for the {@link ShelfResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class ShelfResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/shelves";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ShelfRepository shelfRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private ShelfRepository shelfRepositoryMock;

    @Autowired
    private ShelfMapper shelfMapper;

    @Mock
    private ShelfService shelfServiceMock;

    @Autowired
    private R2dbcEntityTemplate template;

    @Autowired
    private WebTestClient webTestClient;

    private Shelf shelf;

    private Shelf insertedShelf;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Shelf createEntity(R2dbcEntityTemplate template) {
        Shelf shelf = new Shelf().name(DEFAULT_NAME);
        // Add required entity
        User user = template.insert(UserResourceIT.createEntity()).block();
        shelf.setUser(user);
        return shelf;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Shelf createUpdatedEntity(R2dbcEntityTemplate template) {
        Shelf updatedShelf = new Shelf().name(UPDATED_NAME);
        // Add required entity
        User user = template.insert(UserResourceIT.createEntity()).block();
        updatedShelf.setUser(user);
        return updatedShelf;
    }

    public static void deleteEntities(R2dbcEntityTemplate template) {
        try {
            template.getDatabaseClient().sql("DELETE FROM rel_shelf__library_entry").then().block();
            template.delete(Shelf.class).all().block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
        UserResourceIT.deleteEntities(template);
    }

    @BeforeEach
    void initTest() {
        shelf = createEntity(template);
    }

    @AfterEach
    void cleanup() {
        if (insertedShelf != null) {
            shelfRepository.delete(insertedShelf).block();
            insertedShelf = null;
        }
        deleteEntities(template);
    }

    @Test
    void createShelf() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Shelf
        ShelfDTO shelfDTO = shelfMapper.toDto(shelf);
        var returnedShelfDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(shelfDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(ShelfDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the Shelf in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedShelf = shelfMapper.toEntity(returnedShelfDTO);
        assertShelfUpdatableFieldsEquals(returnedShelf, getPersistedShelf(returnedShelf));

        insertedShelf = returnedShelf;
    }

    @Test
    void createShelfWithExistingId() throws Exception {
        // Create the Shelf with an existing ID
        shelf.setId(1L);
        ShelfDTO shelfDTO = shelfMapper.toDto(shelf);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(shelfDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Shelf in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        shelf.setName(null);

        // Create the Shelf, which fails.
        ShelfDTO shelfDTO = shelfMapper.toDto(shelf);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(shelfDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void getAllShelvesAsStream() {
        // Initialize the database
        shelfRepository.save(shelf).block();

        List<Shelf> shelfList = webTestClient
            .get()
            .uri(ENTITY_API_URL)
            .accept(MediaType.APPLICATION_NDJSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentTypeCompatibleWith(MediaType.APPLICATION_NDJSON)
            .returnResult(ShelfDTO.class)
            .getResponseBody()
            .map(shelfMapper::toEntity)
            .filter(shelf::equals)
            .collectList()
            .block(Duration.ofSeconds(5));

        assertThat(shelfList).isNotNull();
        assertThat(shelfList).hasSize(1);
        Shelf testShelf = shelfList.getFirst();

        // Test fails because reactive api returns an empty object instead of null
        // assertShelfAllPropertiesEquals(shelf, testShelf);
        assertShelfUpdatableFieldsEquals(shelf, testShelf);
    }

    @Test
    void getAllShelves() {
        // Initialize the database
        insertedShelf = shelfRepository.save(shelf).block();

        // Get all the shelfList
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
            .value(hasItem(shelf.getId().intValue()))
            .jsonPath("$.[*].name")
            .value(hasItem(DEFAULT_NAME));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllShelvesWithEagerRelationshipsIsEnabled() {
        when(shelfServiceMock.findAllWithEagerRelationships()).thenReturn(Flux.empty());

        webTestClient
            .get()
            .uri(ENTITY_API_URL + "?eagerload=true")
            .exchange()
            .expectStatus()
            .isOk();

        verify(shelfServiceMock, times(1)).findAllWithEagerRelationships();
    }

    @SuppressWarnings({ "unchecked" })
    void getAllShelvesWithEagerRelationshipsIsNotEnabled() {
        when(shelfServiceMock.findAllWithEagerRelationships()).thenReturn(Flux.empty());

        webTestClient
            .get()
            .uri(ENTITY_API_URL + "?eagerload=false")
            .exchange()
            .expectStatus()
            .isOk();
        verify(shelfRepositoryMock, times(1)).findAllWithEagerRelationships(any());
    }

    @Test
    void getShelf() {
        // Initialize the database
        insertedShelf = shelfRepository.save(shelf).block();

        // Get the shelf
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, shelf.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(shelf.getId().intValue()))
            .jsonPath("$.name")
            .value(is(DEFAULT_NAME));
    }

    @Test
    void getNonExistingShelf() {
        // Get the shelf
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingShelf() throws Exception {
        // Initialize the database
        insertedShelf = shelfRepository.save(shelf).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the shelf
        Shelf updatedShelf = shelfRepository.findById(shelf.getId()).block();
        updatedShelf.name(UPDATED_NAME);
        ShelfDTO shelfDTO = shelfMapper.toDto(updatedShelf);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, shelfDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(shelfDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Shelf in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedShelfToMatchAllProperties(updatedShelf);
    }

    @Test
    void putNonExistingShelf() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        shelf.setId(longCount.incrementAndGet());

        // Create the Shelf
        ShelfDTO shelfDTO = shelfMapper.toDto(shelf);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, shelfDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(shelfDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Shelf in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchShelf() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        shelf.setId(longCount.incrementAndGet());

        // Create the Shelf
        ShelfDTO shelfDTO = shelfMapper.toDto(shelf);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(shelfDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Shelf in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamShelf() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        shelf.setId(longCount.incrementAndGet());

        // Create the Shelf
        ShelfDTO shelfDTO = shelfMapper.toDto(shelf);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(shelfDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Shelf in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateShelfWithPatch() throws Exception {
        // Initialize the database
        insertedShelf = shelfRepository.save(shelf).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the shelf using partial update
        Shelf partialUpdatedShelf = new Shelf();
        partialUpdatedShelf.setId(shelf.getId());

        partialUpdatedShelf.name(UPDATED_NAME);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedShelf.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedShelf))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Shelf in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertShelfUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedShelf, shelf), getPersistedShelf(shelf));
    }

    @Test
    void fullUpdateShelfWithPatch() throws Exception {
        // Initialize the database
        insertedShelf = shelfRepository.save(shelf).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the shelf using partial update
        Shelf partialUpdatedShelf = new Shelf();
        partialUpdatedShelf.setId(shelf.getId());

        partialUpdatedShelf.name(UPDATED_NAME);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedShelf.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedShelf))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Shelf in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertShelfUpdatableFieldsEquals(partialUpdatedShelf, getPersistedShelf(partialUpdatedShelf));
    }

    @Test
    void patchNonExistingShelf() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        shelf.setId(longCount.incrementAndGet());

        // Create the Shelf
        ShelfDTO shelfDTO = shelfMapper.toDto(shelf);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, shelfDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(shelfDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Shelf in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchShelf() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        shelf.setId(longCount.incrementAndGet());

        // Create the Shelf
        ShelfDTO shelfDTO = shelfMapper.toDto(shelf);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(shelfDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Shelf in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamShelf() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        shelf.setId(longCount.incrementAndGet());

        // Create the Shelf
        ShelfDTO shelfDTO = shelfMapper.toDto(shelf);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(shelfDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Shelf in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteShelf() {
        // Initialize the database
        insertedShelf = shelfRepository.save(shelf).block();

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the shelf
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, shelf.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return shelfRepository.count().block();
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

    protected Shelf getPersistedShelf(Shelf shelf) {
        return shelfRepository.findById(shelf.getId()).block();
    }

    protected void assertPersistedShelfToMatchAllProperties(Shelf expectedShelf) {
        // Test fails because reactive api returns an empty object instead of null
        // assertShelfAllPropertiesEquals(expectedShelf, getPersistedShelf(expectedShelf));
        assertShelfUpdatableFieldsEquals(expectedShelf, getPersistedShelf(expectedShelf));
    }

    protected void assertPersistedShelfToMatchUpdatableProperties(Shelf expectedShelf) {
        // Test fails because reactive api returns an empty object instead of null
        // assertShelfAllUpdatablePropertiesEquals(expectedShelf, getPersistedShelf(expectedShelf));
        assertShelfUpdatableFieldsEquals(expectedShelf, getPersistedShelf(expectedShelf));
    }
}
