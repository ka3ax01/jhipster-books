package kz.kutuphane.web.rest;

import static kz.kutuphane.domain.BookAsserts.*;
import static kz.kutuphane.web.rest.TestUtil.createUpdateProxyForBean;
import static kz.kutuphane.web.rest.TestUtil.sameInstant;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import kz.kutuphane.IntegrationTest;
import kz.kutuphane.domain.Book;
import kz.kutuphane.repository.BookRepository;
import kz.kutuphane.service.dto.BookDTO;
import kz.kutuphane.service.mapper.BookMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.reactive.server.WebTestClient;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration tests for the {@link BookResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class BookResourceIT {

    private static final String DEFAULT_TITLE = "AAAAAAAAAA";
    private static final String UPDATED_TITLE = "BBBBBBBBBB";

    private static final String DEFAULT_AUTHOR = "AAAAAAAAAA";
    private static final String UPDATED_AUTHOR = "BBBBBBBBBB";

    private static final Integer DEFAULT_PRICE = 0;
    private static final Integer UPDATED_PRICE = 1;
    private static final Integer SMALLER_PRICE = 0 - 1;

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final ZonedDateTime DEFAULT_PUBLISHED_DATE = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);
    private static final ZonedDateTime UPDATED_PUBLISHED_DATE = ZonedDateTime.ofInstant(
        Instant.ofEpochMilli(1796904109438L),
        ZoneOffset.UTC
    );
    private static final ZonedDateTime SMALLER_PUBLISHED_DATE = ZonedDateTime.ofInstant(Instant.ofEpochMilli(-1L), ZoneOffset.UTC);

    private static final String DEFAULT_URL = "AAAAAAAAAA";
    private static final String UPDATED_URL = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/books";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private R2dbcEntityTemplate template;

    @Autowired
    private WebTestClient webTestClient;

    private Book book;

    private Book insertedBook;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Book createEntity() {
        return new Book()
            .title(DEFAULT_TITLE)
            .author(DEFAULT_AUTHOR)
            .price(DEFAULT_PRICE)
            .description(DEFAULT_DESCRIPTION)
            .publishedDate(DEFAULT_PUBLISHED_DATE)
            .url(DEFAULT_URL);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Book createUpdatedEntity() {
        return new Book()
            .title(UPDATED_TITLE)
            .author(UPDATED_AUTHOR)
            .price(UPDATED_PRICE)
            .description(UPDATED_DESCRIPTION)
            .publishedDate(UPDATED_PUBLISHED_DATE)
            .url(UPDATED_URL);
    }

    public static void deleteEntities(R2dbcEntityTemplate template) {
        try {
            template.delete(Book.class).all().block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
    }

    @BeforeEach
    void initTest() {
        book = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedBook != null) {
            bookRepository.delete(insertedBook).block();
            insertedBook = null;
        }
        deleteEntities(template);
    }

    @Test
    void createBook() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Book
        BookDTO bookDTO = bookMapper.toDto(book);
        var returnedBookDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(bookDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(BookDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the Book in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedBook = bookMapper.toEntity(returnedBookDTO);
        assertBookUpdatableFieldsEquals(returnedBook, getPersistedBook(returnedBook));

        insertedBook = returnedBook;
    }

    @Test
    void createBookWithExistingId() throws Exception {
        // Create the Book with an existing ID
        book.setId(1L);
        BookDTO bookDTO = bookMapper.toDto(book);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(bookDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Book in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    void checkTitleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        book.setTitle(null);

        // Create the Book, which fails.
        BookDTO bookDTO = bookMapper.toDto(book);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(bookDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void checkAuthorIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        book.setAuthor(null);

        // Create the Book, which fails.
        BookDTO bookDTO = bookMapper.toDto(book);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(bookDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void checkPriceIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        book.setPrice(null);

        // Create the Book, which fails.
        BookDTO bookDTO = bookMapper.toDto(book);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(bookDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void getAllBooks() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList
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
            .value(hasItem(book.getId().intValue()))
            .jsonPath("$.[*].title")
            .value(hasItem(DEFAULT_TITLE))
            .jsonPath("$.[*].author")
            .value(hasItem(DEFAULT_AUTHOR))
            .jsonPath("$.[*].price")
            .value(hasItem(DEFAULT_PRICE))
            .jsonPath("$.[*].description")
            .value(hasItem(DEFAULT_DESCRIPTION))
            .jsonPath("$.[*].publishedDate")
            .value(hasItem(sameInstant(DEFAULT_PUBLISHED_DATE)))
            .jsonPath("$.[*].url")
            .value(hasItem(DEFAULT_URL));
    }

    @Test
    void getBook() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get the book
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, book.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(book.getId().intValue()))
            .jsonPath("$.title")
            .value(is(DEFAULT_TITLE))
            .jsonPath("$.author")
            .value(is(DEFAULT_AUTHOR))
            .jsonPath("$.price")
            .value(is(DEFAULT_PRICE))
            .jsonPath("$.description")
            .value(is(DEFAULT_DESCRIPTION))
            .jsonPath("$.publishedDate")
            .value(is(sameInstant(DEFAULT_PUBLISHED_DATE)))
            .jsonPath("$.url")
            .value(is(DEFAULT_URL));
    }

    @Test
    void getBooksByIdFiltering() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        Long id = book.getId();

        defaultBookFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultBookFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultBookFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    void getAllBooksByTitleIsEqualToSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where title equals to
        defaultBookFiltering("title.equals=" + DEFAULT_TITLE, "title.equals=" + UPDATED_TITLE);
    }

    @Test
    void getAllBooksByTitleIsInShouldWork() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where title in
        defaultBookFiltering("title.in=" + DEFAULT_TITLE + "," + UPDATED_TITLE, "title.in=" + UPDATED_TITLE);
    }

    @Test
    void getAllBooksByTitleIsNullOrNotNull() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where title is not null
        defaultBookFiltering("title.specified=true", "title.specified=false");
    }

    @Test
    void getAllBooksByTitleContainsSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where title contains
        defaultBookFiltering("title.contains=" + DEFAULT_TITLE, "title.contains=" + UPDATED_TITLE);
    }

    @Test
    void getAllBooksByTitleNotContainsSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where title does not contain
        defaultBookFiltering("title.doesNotContain=" + UPDATED_TITLE, "title.doesNotContain=" + DEFAULT_TITLE);
    }

    @Test
    void getAllBooksByAuthorIsEqualToSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where author equals to
        defaultBookFiltering("author.equals=" + DEFAULT_AUTHOR, "author.equals=" + UPDATED_AUTHOR);
    }

    @Test
    void getAllBooksByAuthorIsInShouldWork() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where author in
        defaultBookFiltering("author.in=" + DEFAULT_AUTHOR + "," + UPDATED_AUTHOR, "author.in=" + UPDATED_AUTHOR);
    }

    @Test
    void getAllBooksByAuthorIsNullOrNotNull() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where author is not null
        defaultBookFiltering("author.specified=true", "author.specified=false");
    }

    @Test
    void getAllBooksByAuthorContainsSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where author contains
        defaultBookFiltering("author.contains=" + DEFAULT_AUTHOR, "author.contains=" + UPDATED_AUTHOR);
    }

    @Test
    void getAllBooksByAuthorNotContainsSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where author does not contain
        defaultBookFiltering("author.doesNotContain=" + UPDATED_AUTHOR, "author.doesNotContain=" + DEFAULT_AUTHOR);
    }

    @Test
    void getAllBooksByPriceIsEqualToSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where price equals to
        defaultBookFiltering("price.equals=" + DEFAULT_PRICE, "price.equals=" + UPDATED_PRICE);
    }

    @Test
    void getAllBooksByPriceIsInShouldWork() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where price in
        defaultBookFiltering("price.in=" + DEFAULT_PRICE + "," + UPDATED_PRICE, "price.in=" + UPDATED_PRICE);
    }

    @Test
    void getAllBooksByPriceIsNullOrNotNull() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where price is not null
        defaultBookFiltering("price.specified=true", "price.specified=false");
    }

    @Test
    void getAllBooksByPriceIsGreaterThanOrEqualToSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where price is greater than or equal to
        defaultBookFiltering("price.greaterThanOrEqual=" + DEFAULT_PRICE, "price.greaterThanOrEqual=" + UPDATED_PRICE);
    }

    @Test
    void getAllBooksByPriceIsLessThanOrEqualToSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where price is less than or equal to
        defaultBookFiltering("price.lessThanOrEqual=" + DEFAULT_PRICE, "price.lessThanOrEqual=" + SMALLER_PRICE);
    }

    @Test
    void getAllBooksByPriceIsLessThanSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where price is less than
        defaultBookFiltering("price.lessThan=" + UPDATED_PRICE, "price.lessThan=" + DEFAULT_PRICE);
    }

    @Test
    void getAllBooksByPriceIsGreaterThanSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where price is greater than
        defaultBookFiltering("price.greaterThan=" + SMALLER_PRICE, "price.greaterThan=" + DEFAULT_PRICE);
    }

    @Test
    void getAllBooksByDescriptionIsEqualToSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where description equals to
        defaultBookFiltering("description.equals=" + DEFAULT_DESCRIPTION, "description.equals=" + UPDATED_DESCRIPTION);
    }

    @Test
    void getAllBooksByDescriptionIsInShouldWork() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where description in
        defaultBookFiltering("description.in=" + DEFAULT_DESCRIPTION + "," + UPDATED_DESCRIPTION, "description.in=" + UPDATED_DESCRIPTION);
    }

    @Test
    void getAllBooksByDescriptionIsNullOrNotNull() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where description is not null
        defaultBookFiltering("description.specified=true", "description.specified=false");
    }

    @Test
    void getAllBooksByDescriptionContainsSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where description contains
        defaultBookFiltering("description.contains=" + DEFAULT_DESCRIPTION, "description.contains=" + UPDATED_DESCRIPTION);
    }

    @Test
    void getAllBooksByDescriptionNotContainsSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where description does not contain
        defaultBookFiltering("description.doesNotContain=" + UPDATED_DESCRIPTION, "description.doesNotContain=" + DEFAULT_DESCRIPTION);
    }

    @Test
    void getAllBooksByPublishedDateIsEqualToSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where publishedDate equals to
        defaultBookFiltering("publishedDate.equals=" + DEFAULT_PUBLISHED_DATE, "publishedDate.equals=" + UPDATED_PUBLISHED_DATE);
    }

    @Test
    void getAllBooksByPublishedDateIsInShouldWork() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where publishedDate in
        defaultBookFiltering(
            "publishedDate.in=" + DEFAULT_PUBLISHED_DATE + "," + UPDATED_PUBLISHED_DATE,
            "publishedDate.in=" + UPDATED_PUBLISHED_DATE
        );
    }

    @Test
    void getAllBooksByPublishedDateIsNullOrNotNull() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where publishedDate is not null
        defaultBookFiltering("publishedDate.specified=true", "publishedDate.specified=false");
    }

    @Test
    void getAllBooksByPublishedDateIsGreaterThanOrEqualToSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where publishedDate is greater than or equal to
        defaultBookFiltering(
            "publishedDate.greaterThanOrEqual=" + DEFAULT_PUBLISHED_DATE,
            "publishedDate.greaterThanOrEqual=" + UPDATED_PUBLISHED_DATE
        );
    }

    @Test
    void getAllBooksByPublishedDateIsLessThanOrEqualToSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where publishedDate is less than or equal to
        defaultBookFiltering(
            "publishedDate.lessThanOrEqual=" + DEFAULT_PUBLISHED_DATE,
            "publishedDate.lessThanOrEqual=" + SMALLER_PUBLISHED_DATE
        );
    }

    @Test
    void getAllBooksByPublishedDateIsLessThanSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where publishedDate is less than
        defaultBookFiltering("publishedDate.lessThan=" + UPDATED_PUBLISHED_DATE, "publishedDate.lessThan=" + DEFAULT_PUBLISHED_DATE);
    }

    @Test
    void getAllBooksByPublishedDateIsGreaterThanSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where publishedDate is greater than
        defaultBookFiltering("publishedDate.greaterThan=" + SMALLER_PUBLISHED_DATE, "publishedDate.greaterThan=" + DEFAULT_PUBLISHED_DATE);
    }

    @Test
    void getAllBooksByUrlIsEqualToSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where url equals to
        defaultBookFiltering("url.equals=" + DEFAULT_URL, "url.equals=" + UPDATED_URL);
    }

    @Test
    void getAllBooksByUrlIsInShouldWork() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where url in
        defaultBookFiltering("url.in=" + DEFAULT_URL + "," + UPDATED_URL, "url.in=" + UPDATED_URL);
    }

    @Test
    void getAllBooksByUrlIsNullOrNotNull() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where url is not null
        defaultBookFiltering("url.specified=true", "url.specified=false");
    }

    @Test
    void getAllBooksByUrlContainsSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where url contains
        defaultBookFiltering("url.contains=" + DEFAULT_URL, "url.contains=" + UPDATED_URL);
    }

    @Test
    void getAllBooksByUrlNotContainsSomething() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        // Get all the bookList where url does not contain
        defaultBookFiltering("url.doesNotContain=" + UPDATED_URL, "url.doesNotContain=" + DEFAULT_URL);
    }

    private void defaultBookFiltering(String shouldBeFound, String shouldNotBeFound) {
        defaultBookShouldBeFound(shouldBeFound);
        defaultBookShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultBookShouldBeFound(String filter) {
        webTestClient
            .get()
            .uri(ENTITY_API_URL + "?sort=id,desc&" + filter)
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.[*].id")
            .value(hasItem(book.getId().intValue()))
            .jsonPath("$.[*].title")
            .value(hasItem(DEFAULT_TITLE))

            .jsonPath("$.[*].author")
            .value(hasItem(DEFAULT_AUTHOR))

            .jsonPath("$.[*].price")
            .value(hasItem(DEFAULT_PRICE))

            .jsonPath("$.[*].description")
            .value(hasItem(DEFAULT_DESCRIPTION))

            .jsonPath("$.[*].publishedDate")
            .value(hasItem(sameInstant(DEFAULT_PUBLISHED_DATE)))

            .jsonPath("$.[*].url")
            .value(hasItem(DEFAULT_URL));

        // Check, that the count call also returns 1
        webTestClient
            .get()
            .uri(ENTITY_API_URL + "/count?sort=id,desc&" + filter)
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$")
            .value(is(1));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultBookShouldNotBeFound(String filter) {
        webTestClient
            .get()
            .uri(ENTITY_API_URL + "?sort=id,desc&" + filter)
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$")
            .isArray()
            .jsonPath("$")
            .isEmpty();

        // Check, that the count call also returns 0
        webTestClient
            .get()
            .uri(ENTITY_API_URL + "/count?sort=id,desc&" + filter)
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$")
            .value(is(0));
    }

    @Test
    void getNonExistingBook() {
        // Get the book
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingBook() throws Exception {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the book
        Book updatedBook = bookRepository.findById(book.getId()).block();
        updatedBook
            .title(UPDATED_TITLE)
            .author(UPDATED_AUTHOR)
            .price(UPDATED_PRICE)
            .description(UPDATED_DESCRIPTION)
            .publishedDate(UPDATED_PUBLISHED_DATE)
            .url(UPDATED_URL);
        BookDTO bookDTO = bookMapper.toDto(updatedBook);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, bookDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(bookDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Book in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedBookToMatchAllProperties(updatedBook);
    }

    @Test
    void putNonExistingBook() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        book.setId(longCount.incrementAndGet());

        // Create the Book
        BookDTO bookDTO = bookMapper.toDto(book);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, bookDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(bookDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Book in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchBook() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        book.setId(longCount.incrementAndGet());

        // Create the Book
        BookDTO bookDTO = bookMapper.toDto(book);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(bookDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Book in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamBook() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        book.setId(longCount.incrementAndGet());

        // Create the Book
        BookDTO bookDTO = bookMapper.toDto(book);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(bookDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Book in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateBookWithPatch() throws Exception {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the book using partial update
        Book partialUpdatedBook = new Book();
        partialUpdatedBook.setId(book.getId());

        partialUpdatedBook.author(UPDATED_AUTHOR).publishedDate(UPDATED_PUBLISHED_DATE);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedBook.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedBook))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Book in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertBookUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedBook, book), getPersistedBook(book));
    }

    @Test
    void fullUpdateBookWithPatch() throws Exception {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the book using partial update
        Book partialUpdatedBook = new Book();
        partialUpdatedBook.setId(book.getId());

        partialUpdatedBook
            .title(UPDATED_TITLE)
            .author(UPDATED_AUTHOR)
            .price(UPDATED_PRICE)
            .description(UPDATED_DESCRIPTION)
            .publishedDate(UPDATED_PUBLISHED_DATE)
            .url(UPDATED_URL);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedBook.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedBook))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Book in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertBookUpdatableFieldsEquals(partialUpdatedBook, getPersistedBook(partialUpdatedBook));
    }

    @Test
    void patchNonExistingBook() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        book.setId(longCount.incrementAndGet());

        // Create the Book
        BookDTO bookDTO = bookMapper.toDto(book);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, bookDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(bookDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Book in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchBook() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        book.setId(longCount.incrementAndGet());

        // Create the Book
        BookDTO bookDTO = bookMapper.toDto(book);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(bookDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Book in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamBook() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        book.setId(longCount.incrementAndGet());

        // Create the Book
        BookDTO bookDTO = bookMapper.toDto(book);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(bookDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Book in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteBook() {
        // Initialize the database
        insertedBook = bookRepository.save(book).block();

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the book
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, book.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return bookRepository.count().block();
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

    protected Book getPersistedBook(Book book) {
        return bookRepository.findById(book.getId()).block();
    }

    protected void assertPersistedBookToMatchAllProperties(Book expectedBook) {
        // Test fails because reactive api returns an empty object instead of null
        // assertBookAllPropertiesEquals(expectedBook, getPersistedBook(expectedBook));
        assertBookUpdatableFieldsEquals(expectedBook, getPersistedBook(expectedBook));
    }

    protected void assertPersistedBookToMatchUpdatableProperties(Book expectedBook) {
        // Test fails because reactive api returns an empty object instead of null
        // assertBookAllUpdatablePropertiesEquals(expectedBook, getPersistedBook(expectedBook));
        assertBookUpdatableFieldsEquals(expectedBook, getPersistedBook(expectedBook));
    }
}
