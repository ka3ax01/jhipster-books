package kz.kutuphane.web.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import kz.kutuphane.repository.ShelfBookRepository;
import kz.kutuphane.service.ShelfBookService;
import kz.kutuphane.service.dto.ShelfBookDTO;
import kz.kutuphane.web.rest.errors.BadRequestAlertException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.reactive.ResponseUtil;

/**
 * REST controller for managing {@link kz.kutuphane.domain.ShelfBook}.
 */
@RestController
@RequestMapping("/api/shelf-books")
public class ShelfBookResource {

    private static final Logger LOG = LoggerFactory.getLogger(ShelfBookResource.class);

    private static final String ENTITY_NAME = "shelfBook";

    @Value("${jhipster.clientApp.name:kutuphane}")
    private String applicationName;

    private final ShelfBookService shelfBookService;

    private final ShelfBookRepository shelfBookRepository;

    public ShelfBookResource(ShelfBookService shelfBookService, ShelfBookRepository shelfBookRepository) {
        this.shelfBookService = shelfBookService;
        this.shelfBookRepository = shelfBookRepository;
    }

    /**
     * {@code POST  /shelf-books} : Create a new shelfBook.
     *
     * @param shelfBookDTO the shelfBookDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new shelfBookDTO, or with status {@code 400 (Bad Request)} if the shelfBook already has an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public Mono<ResponseEntity<ShelfBookDTO>> createShelfBook(@Valid @RequestBody ShelfBookDTO shelfBookDTO) throws URISyntaxException {
        LOG.debug("REST request to save ShelfBook : {}", shelfBookDTO);
        if (shelfBookDTO.getId() != null) {
            throw new BadRequestAlertException("A new shelfBook cannot already have an ID", ENTITY_NAME, "idexists");
        }
        return shelfBookService.save(shelfBookDTO).map(result -> {
            try {
                return ResponseEntity.created(new URI("/api/shelf-books/" + result.getId()))
                    .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME, result.getId().toString()))
                    .body(result);
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * {@code PUT  /shelf-books/:id} : Updates an existing shelfBook.
     *
     * @param id the id of the shelfBookDTO to save.
     * @param shelfBookDTO the shelfBookDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated shelfBookDTO,
     * or with status {@code 400 (Bad Request)} if the shelfBookDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the shelfBookDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public Mono<ResponseEntity<ShelfBookDTO>> updateShelfBook(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ShelfBookDTO shelfBookDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update ShelfBook : {}, {}", id, shelfBookDTO);
        if (shelfBookDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, shelfBookDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return shelfBookRepository.existsById(id).flatMap(exists -> {
            if (!exists) {
                return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
            }

            return shelfBookService
                .update(shelfBookDTO)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
                .map(result ->
                    ResponseEntity.ok()
                        .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, result.getId().toString()))
                        .body(result)
                );
        });
    }

    /**
     * {@code PATCH  /shelf-books/:id} : Partial updates given fields of an existing shelfBook, field will ignore if it is null
     *
     * @param id the id of the shelfBookDTO to save.
     * @param shelfBookDTO the shelfBookDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated shelfBookDTO,
     * or with status {@code 400 (Bad Request)} if the shelfBookDTO is not valid,
     * or with status {@code 404 (Not Found)} if the shelfBookDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the shelfBookDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public Mono<ResponseEntity<ShelfBookDTO>> partialUpdateShelfBook(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ShelfBookDTO shelfBookDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partially update ShelfBook : {}, {}", id, shelfBookDTO);
        if (shelfBookDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, shelfBookDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return shelfBookRepository.existsById(id).flatMap(exists -> {
            if (!exists) {
                return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
            }

            Mono<ShelfBookDTO> result = shelfBookService.partialUpdate(shelfBookDTO);

            return result.switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND))).map(res ->
                ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, res.getId().toString()))
                    .body(res)
            );
        });
    }

    /**
     * {@code GET  /shelf-books} : get all the Shelf Books.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Shelf Books in body.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<List<ShelfBookDTO>> getAllShelfBooks(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all ShelfBooks");
        if (eagerload) {
            return shelfBookService.findAllWithEagerRelationships().collectList();
        } else {
            return shelfBookService.findAll().collectList();
        }
    }

    /**
     * {@code GET  /shelf-books} : get all the Shelf Books as a stream.
     * @return the {@link Flux} of Shelf Books.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_NDJSON_VALUE)
    public Flux<ShelfBookDTO> getAllShelfBooksAsStream() {
        LOG.debug("REST request to get all ShelfBooks as a stream");
        return shelfBookService.findAll();
    }

    /**
     * {@code GET  /shelf-books/:id} : get the "id" shelfBook.
     *
     * @param id the id of the shelfBookDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the shelfBookDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<ShelfBookDTO>> getShelfBook(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ShelfBook : {}", id);
        Mono<ShelfBookDTO> shelfBookDTO = shelfBookService.findOne(id);
        return ResponseUtil.wrapOrNotFound(shelfBookDTO);
    }

    /**
     * {@code DELETE  /shelf-books/:id} : delete the "id" shelfBook.
     *
     * @param id the id of the shelfBookDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteShelfBook(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ShelfBook : {}", id);
        return shelfBookService
            .delete(id)

            .then(
                Mono.just(
                    ResponseEntity.noContent()
                        .headers(HeaderUtil.createEntityDeletionAlert(applicationName, false, ENTITY_NAME, id.toString()))
                        .build()
                )
            );
    }
}
