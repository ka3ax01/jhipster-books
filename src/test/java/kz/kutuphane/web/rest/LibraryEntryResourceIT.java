package kz.kutuphane.web.rest;

import static kz.kutuphane.domain.LibraryEntryAsserts.*;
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
import kz.kutuphane.domain.Book;
import kz.kutuphane.domain.LibraryEntry;
import kz.kutuphane.domain.User;
import kz.kutuphane.domain.enumeration.ReadingStatus;
import kz.kutuphane.repository.LibraryEntryRepository;
import kz.kutuphane.repository.UserRepository;
import kz.kutuphane.service.LibraryEntryService;
import kz.kutuphane.service.dto.LibraryEntryDTO;
import kz.kutuphane.service.mapper.LibraryEntryMapper;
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
 * Integration tests for the {@link LibraryEntryResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class LibraryEntryResourceIT {

    private static final ReadingStatus DEFAULT_STATUS = ReadingStatus.UNSET;
    private static final ReadingStatus UPDATED_STATUS = ReadingStatus.READING;

    private static final Boolean DEFAULT_FAVORITE = false;
    private static final Boolean UPDATED_FAVORITE = true;

    private static final String ENTITY_API_URL = "/api/library-entries";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private LibraryEntryRepository libraryEntryRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private LibraryEntryRepository libraryEntryRepositoryMock;

    @Autowired
    private LibraryEntryMapper libraryEntryMapper;

    @Mock
    private LibraryEntryService libraryEntryServiceMock;

    @Autowired
    private R2dbcEntityTemplate template;

    @Autowired
    private WebTestClient webTestClient;

    private LibraryEntry libraryEntry;

    private LibraryEntry insertedLibraryEntry;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LibraryEntry createEntity(R2dbcEntityTemplate template) {
        LibraryEntry libraryEntry = new LibraryEntry().status(DEFAULT_STATUS).favorite(DEFAULT_FAVORITE);
        // Add required entity
        User user = template.insert(UserResourceIT.createEntity()).block();
        libraryEntry.setUser(user);
        // Add required entity
        Book book;
        book = template.insert(BookResourceIT.createEntity()).block();
        libraryEntry.setBook(book);
        return libraryEntry;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LibraryEntry createUpdatedEntity(R2dbcEntityTemplate template) {
        LibraryEntry updatedLibraryEntry = new LibraryEntry().status(UPDATED_STATUS).favorite(UPDATED_FAVORITE);
        // Add required entity
        User user = template.insert(UserResourceIT.createEntity()).block();
        updatedLibraryEntry.setUser(user);
        // Add required entity
        Book book;
        book = template.insert(BookResourceIT.createUpdatedEntity()).block();
        updatedLibraryEntry.setBook(book);
        return updatedLibraryEntry;
    }

    public static void deleteEntities(R2dbcEntityTemplate template) {
        try {
            template.delete(LibraryEntry.class).all().block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
        UserResourceIT.deleteEntities(template);
        BookResourceIT.deleteEntities(template);
    }

    @BeforeEach
    void initTest() {
        libraryEntry = createEntity(template);
    }

    @AfterEach
    void cleanup() {
        if (insertedLibraryEntry != null) {
            libraryEntryRepository.delete(insertedLibraryEntry).block();
            insertedLibraryEntry = null;
        }
        deleteEntities(template);
    }

    @Test
    void createLibraryEntry() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the LibraryEntry
        LibraryEntryDTO libraryEntryDTO = libraryEntryMapper.toDto(libraryEntry);
        var returnedLibraryEntryDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(libraryEntryDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(LibraryEntryDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the LibraryEntry in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedLibraryEntry = libraryEntryMapper.toEntity(returnedLibraryEntryDTO);
        assertLibraryEntryUpdatableFieldsEquals(returnedLibraryEntry, getPersistedLibraryEntry(returnedLibraryEntry));

        insertedLibraryEntry = returnedLibraryEntry;
    }

    @Test
    void createLibraryEntryWithExistingId() throws Exception {
        // Create the LibraryEntry with an existing ID
        libraryEntry.setId(1L);
        LibraryEntryDTO libraryEntryDTO = libraryEntryMapper.toDto(libraryEntry);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(libraryEntryDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the LibraryEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        libraryEntry.setStatus(null);

        // Create the LibraryEntry, which fails.
        LibraryEntryDTO libraryEntryDTO = libraryEntryMapper.toDto(libraryEntry);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(libraryEntryDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void checkFavoriteIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        libraryEntry.setFavorite(null);

        // Create the LibraryEntry, which fails.
        LibraryEntryDTO libraryEntryDTO = libraryEntryMapper.toDto(libraryEntry);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(libraryEntryDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void getAllLibraryEntriesAsStream() {
        // Initialize the database
        libraryEntryRepository.save(libraryEntry).block();

        List<LibraryEntry> libraryEntryList = webTestClient
            .get()
            .uri(ENTITY_API_URL)
            .accept(MediaType.APPLICATION_NDJSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentTypeCompatibleWith(MediaType.APPLICATION_NDJSON)
            .returnResult(LibraryEntryDTO.class)
            .getResponseBody()
            .map(libraryEntryMapper::toEntity)
            .filter(libraryEntry::equals)
            .collectList()
            .block(Duration.ofSeconds(5));

        assertThat(libraryEntryList).isNotNull();
        assertThat(libraryEntryList).hasSize(1);
        LibraryEntry testLibraryEntry = libraryEntryList.getFirst();

        // Test fails because reactive api returns an empty object instead of null
        // assertLibraryEntryAllPropertiesEquals(libraryEntry, testLibraryEntry);
        assertLibraryEntryUpdatableFieldsEquals(libraryEntry, testLibraryEntry);
    }

    @Test
    void getAllLibraryEntries() {
        // Initialize the database
        insertedLibraryEntry = libraryEntryRepository.save(libraryEntry).block();

        // Get all the libraryEntryList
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
            .value(hasItem(libraryEntry.getId().intValue()))
            .jsonPath("$.[*].status")
            .value(hasItem(DEFAULT_STATUS.toString()))
            .jsonPath("$.[*].favorite")
            .value(hasItem(DEFAULT_FAVORITE));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllLibraryEntriesWithEagerRelationshipsIsEnabled() {
        when(libraryEntryServiceMock.findAllWithEagerRelationships()).thenReturn(Flux.empty());

        webTestClient
            .get()
            .uri(ENTITY_API_URL + "?eagerload=true")
            .exchange()
            .expectStatus()
            .isOk();

        verify(libraryEntryServiceMock, times(1)).findAllWithEagerRelationships();
    }

    @SuppressWarnings({ "unchecked" })
    void getAllLibraryEntriesWithEagerRelationshipsIsNotEnabled() {
        when(libraryEntryServiceMock.findAllWithEagerRelationships()).thenReturn(Flux.empty());

        webTestClient
            .get()
            .uri(ENTITY_API_URL + "?eagerload=false")
            .exchange()
            .expectStatus()
            .isOk();
        verify(libraryEntryRepositoryMock, times(1)).findAllWithEagerRelationships(any());
    }

    @Test
    void getLibraryEntry() {
        // Initialize the database
        insertedLibraryEntry = libraryEntryRepository.save(libraryEntry).block();

        // Get the libraryEntry
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, libraryEntry.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(libraryEntry.getId().intValue()))
            .jsonPath("$.status")
            .value(is(DEFAULT_STATUS.toString()))
            .jsonPath("$.favorite")
            .value(is(DEFAULT_FAVORITE));
    }

    @Test
    void getNonExistingLibraryEntry() {
        // Get the libraryEntry
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingLibraryEntry() throws Exception {
        // Initialize the database
        insertedLibraryEntry = libraryEntryRepository.save(libraryEntry).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the libraryEntry
        LibraryEntry updatedLibraryEntry = libraryEntryRepository.findById(libraryEntry.getId()).block();
        updatedLibraryEntry.status(UPDATED_STATUS).favorite(UPDATED_FAVORITE);
        LibraryEntryDTO libraryEntryDTO = libraryEntryMapper.toDto(updatedLibraryEntry);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, libraryEntryDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(libraryEntryDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the LibraryEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedLibraryEntryToMatchAllProperties(updatedLibraryEntry);
    }

    @Test
    void putNonExistingLibraryEntry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        libraryEntry.setId(longCount.incrementAndGet());

        // Create the LibraryEntry
        LibraryEntryDTO libraryEntryDTO = libraryEntryMapper.toDto(libraryEntry);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, libraryEntryDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(libraryEntryDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the LibraryEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchLibraryEntry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        libraryEntry.setId(longCount.incrementAndGet());

        // Create the LibraryEntry
        LibraryEntryDTO libraryEntryDTO = libraryEntryMapper.toDto(libraryEntry);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(libraryEntryDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the LibraryEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamLibraryEntry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        libraryEntry.setId(longCount.incrementAndGet());

        // Create the LibraryEntry
        LibraryEntryDTO libraryEntryDTO = libraryEntryMapper.toDto(libraryEntry);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(libraryEntryDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the LibraryEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateLibraryEntryWithPatch() throws Exception {
        // Initialize the database
        insertedLibraryEntry = libraryEntryRepository.save(libraryEntry).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the libraryEntry using partial update
        LibraryEntry partialUpdatedLibraryEntry = new LibraryEntry();
        partialUpdatedLibraryEntry.setId(libraryEntry.getId());

        partialUpdatedLibraryEntry.status(UPDATED_STATUS);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedLibraryEntry.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedLibraryEntry))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the LibraryEntry in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLibraryEntryUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedLibraryEntry, libraryEntry),
            getPersistedLibraryEntry(libraryEntry)
        );
    }

    @Test
    void fullUpdateLibraryEntryWithPatch() throws Exception {
        // Initialize the database
        insertedLibraryEntry = libraryEntryRepository.save(libraryEntry).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the libraryEntry using partial update
        LibraryEntry partialUpdatedLibraryEntry = new LibraryEntry();
        partialUpdatedLibraryEntry.setId(libraryEntry.getId());

        partialUpdatedLibraryEntry.status(UPDATED_STATUS).favorite(UPDATED_FAVORITE);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedLibraryEntry.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedLibraryEntry))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the LibraryEntry in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLibraryEntryUpdatableFieldsEquals(partialUpdatedLibraryEntry, getPersistedLibraryEntry(partialUpdatedLibraryEntry));
    }

    @Test
    void patchNonExistingLibraryEntry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        libraryEntry.setId(longCount.incrementAndGet());

        // Create the LibraryEntry
        LibraryEntryDTO libraryEntryDTO = libraryEntryMapper.toDto(libraryEntry);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, libraryEntryDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(libraryEntryDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the LibraryEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchLibraryEntry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        libraryEntry.setId(longCount.incrementAndGet());

        // Create the LibraryEntry
        LibraryEntryDTO libraryEntryDTO = libraryEntryMapper.toDto(libraryEntry);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(libraryEntryDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the LibraryEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamLibraryEntry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        libraryEntry.setId(longCount.incrementAndGet());

        // Create the LibraryEntry
        LibraryEntryDTO libraryEntryDTO = libraryEntryMapper.toDto(libraryEntry);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(libraryEntryDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the LibraryEntry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteLibraryEntry() {
        // Initialize the database
        insertedLibraryEntry = libraryEntryRepository.save(libraryEntry).block();

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the libraryEntry
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, libraryEntry.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return libraryEntryRepository.count().block();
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

    protected LibraryEntry getPersistedLibraryEntry(LibraryEntry libraryEntry) {
        return libraryEntryRepository.findById(libraryEntry.getId()).block();
    }

    protected void assertPersistedLibraryEntryToMatchAllProperties(LibraryEntry expectedLibraryEntry) {
        // Test fails because reactive api returns an empty object instead of null
        // assertLibraryEntryAllPropertiesEquals(expectedLibraryEntry, getPersistedLibraryEntry(expectedLibraryEntry));
        assertLibraryEntryUpdatableFieldsEquals(expectedLibraryEntry, getPersistedLibraryEntry(expectedLibraryEntry));
    }

    protected void assertPersistedLibraryEntryToMatchUpdatableProperties(LibraryEntry expectedLibraryEntry) {
        // Test fails because reactive api returns an empty object instead of null
        // assertLibraryEntryAllUpdatablePropertiesEquals(expectedLibraryEntry, getPersistedLibraryEntry(expectedLibraryEntry));
        assertLibraryEntryUpdatableFieldsEquals(expectedLibraryEntry, getPersistedLibraryEntry(expectedLibraryEntry));
    }
}
