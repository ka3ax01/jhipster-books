package kz.kutuphane.web.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import kz.kutuphane.repository.ShelfRepository;
import kz.kutuphane.service.ShelfService;
import kz.kutuphane.service.dto.ShelfDTO;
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
 * REST controller for managing {@link kz.kutuphane.domain.Shelf}.
 */
@RestController
@RequestMapping("/api/shelves")
public class ShelfResource {

    private static final Logger LOG = LoggerFactory.getLogger(ShelfResource.class);

    private static final String ENTITY_NAME = "shelf";

    @Value("${jhipster.clientApp.name:kutuphane}")
    private String applicationName;

    private final ShelfService shelfService;

    private final ShelfRepository shelfRepository;

    public ShelfResource(ShelfService shelfService, ShelfRepository shelfRepository) {
        this.shelfService = shelfService;
        this.shelfRepository = shelfRepository;
    }

    /**
     * {@code POST  /shelves} : Create a new shelf.
     *
     * @param shelfDTO the shelfDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new shelfDTO, or with status {@code 400 (Bad Request)} if the shelf already has an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public Mono<ResponseEntity<ShelfDTO>> createShelf(@Valid @RequestBody ShelfDTO shelfDTO) throws URISyntaxException {
        LOG.debug("REST request to save Shelf : {}", shelfDTO);
        if (shelfDTO.getId() != null) {
            throw new BadRequestAlertException("A new shelf cannot already have an ID", ENTITY_NAME, "idexists");
        }
        return shelfService.save(shelfDTO).map(result -> {
            try {
                return ResponseEntity.created(new URI("/api/shelves/" + result.getId()))
                    .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME, result.getId().toString()))
                    .body(result);
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * {@code PUT  /shelves/:id} : Updates an existing shelf.
     *
     * @param id the id of the shelfDTO to save.
     * @param shelfDTO the shelfDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated shelfDTO,
     * or with status {@code 400 (Bad Request)} if the shelfDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the shelfDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public Mono<ResponseEntity<ShelfDTO>> updateShelf(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ShelfDTO shelfDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Shelf : {}, {}", id, shelfDTO);
        if (shelfDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, shelfDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return shelfRepository.existsById(id).flatMap(exists -> {
            if (!exists) {
                return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
            }

            return shelfService
                .update(shelfDTO)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
                .map(result ->
                    ResponseEntity.ok()
                        .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, result.getId().toString()))
                        .body(result)
                );
        });
    }

    /**
     * {@code PATCH  /shelves/:id} : Partial updates given fields of an existing shelf, field will ignore if it is null
     *
     * @param id the id of the shelfDTO to save.
     * @param shelfDTO the shelfDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated shelfDTO,
     * or with status {@code 400 (Bad Request)} if the shelfDTO is not valid,
     * or with status {@code 404 (Not Found)} if the shelfDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the shelfDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public Mono<ResponseEntity<ShelfDTO>> partialUpdateShelf(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ShelfDTO shelfDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partially update Shelf : {}, {}", id, shelfDTO);
        if (shelfDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, shelfDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return shelfRepository.existsById(id).flatMap(exists -> {
            if (!exists) {
                return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
            }

            Mono<ShelfDTO> result = shelfService.partialUpdate(shelfDTO);

            return result.switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND))).map(res ->
                ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, res.getId().toString()))
                    .body(res)
            );
        });
    }

    /**
     * {@code GET  /shelves} : get all the Shelves.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Shelves in body.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<List<ShelfDTO>> getAllShelves(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all Shelves");
        if (eagerload) {
            return shelfService.findAllWithEagerRelationships().collectList();
        } else {
            return shelfService.findAll().collectList();
        }
    }

    /**
     * {@code GET  /shelves} : get all the Shelves as a stream.
     * @return the {@link Flux} of Shelves.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_NDJSON_VALUE)
    public Flux<ShelfDTO> getAllShelvesAsStream() {
        LOG.debug("REST request to get all Shelves as a stream");
        return shelfService.findAll();
    }

    /**
     * {@code GET  /shelves/:id} : get the "id" shelf.
     *
     * @param id the id of the shelfDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the shelfDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<ShelfDTO>> getShelf(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Shelf : {}", id);
        Mono<ShelfDTO> shelfDTO = shelfService.findOne(id);
        return ResponseUtil.wrapOrNotFound(shelfDTO);
    }

    /**
     * {@code DELETE  /shelves/:id} : delete the "id" shelf.
     *
     * @param id the id of the shelfDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteShelf(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Shelf : {}", id);
        return shelfService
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
