package kz.kutuphane.web.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import kz.kutuphane.repository.LibraryEntryRepository;
import kz.kutuphane.service.LibraryEntryService;
import kz.kutuphane.service.dto.LibraryEntryDTO;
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
 * REST controller for managing {@link kz.kutuphane.domain.LibraryEntry}.
 */
@RestController
@RequestMapping("/api/library-entries")
public class LibraryEntryResource {

    private static final Logger LOG = LoggerFactory.getLogger(LibraryEntryResource.class);

    private static final String ENTITY_NAME = "libraryEntry";

    @Value("${jhipster.clientApp.name:kutuphane}")
    private String applicationName;

    private final LibraryEntryService libraryEntryService;

    private final LibraryEntryRepository libraryEntryRepository;

    public LibraryEntryResource(LibraryEntryService libraryEntryService, LibraryEntryRepository libraryEntryRepository) {
        this.libraryEntryService = libraryEntryService;
        this.libraryEntryRepository = libraryEntryRepository;
    }

    /**
     * {@code POST  /library-entries} : Create a new libraryEntry.
     *
     * @param libraryEntryDTO the libraryEntryDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new libraryEntryDTO, or with status {@code 400 (Bad Request)} if the libraryEntry already has an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public Mono<ResponseEntity<LibraryEntryDTO>> createLibraryEntry(@Valid @RequestBody LibraryEntryDTO libraryEntryDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save LibraryEntry : {}", libraryEntryDTO);
        if (libraryEntryDTO.getId() != null) {
            throw new BadRequestAlertException("A new libraryEntry cannot already have an ID", ENTITY_NAME, "idexists");
        }
        return libraryEntryService.save(libraryEntryDTO).map(result -> {
            try {
                return ResponseEntity.created(new URI("/api/library-entries/" + result.getId()))
                    .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME, result.getId().toString()))
                    .body(result);
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * {@code PUT  /library-entries/:id} : Updates an existing libraryEntry.
     *
     * @param id the id of the libraryEntryDTO to save.
     * @param libraryEntryDTO the libraryEntryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated libraryEntryDTO,
     * or with status {@code 400 (Bad Request)} if the libraryEntryDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the libraryEntryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public Mono<ResponseEntity<LibraryEntryDTO>> updateLibraryEntry(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody LibraryEntryDTO libraryEntryDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update LibraryEntry : {}, {}", id, libraryEntryDTO);
        if (libraryEntryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, libraryEntryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return libraryEntryRepository.existsById(id).flatMap(exists -> {
            if (!exists) {
                return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
            }

            return libraryEntryService
                .update(libraryEntryDTO)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
                .map(result ->
                    ResponseEntity.ok()
                        .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, result.getId().toString()))
                        .body(result)
                );
        });
    }

    /**
     * {@code PATCH  /library-entries/:id} : Partial updates given fields of an existing libraryEntry, field will ignore if it is null
     *
     * @param id the id of the libraryEntryDTO to save.
     * @param libraryEntryDTO the libraryEntryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated libraryEntryDTO,
     * or with status {@code 400 (Bad Request)} if the libraryEntryDTO is not valid,
     * or with status {@code 404 (Not Found)} if the libraryEntryDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the libraryEntryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public Mono<ResponseEntity<LibraryEntryDTO>> partialUpdateLibraryEntry(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody LibraryEntryDTO libraryEntryDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partially update LibraryEntry : {}, {}", id, libraryEntryDTO);
        if (libraryEntryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, libraryEntryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return libraryEntryRepository.existsById(id).flatMap(exists -> {
            if (!exists) {
                return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
            }

            Mono<LibraryEntryDTO> result = libraryEntryService.partialUpdate(libraryEntryDTO);

            return result.switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND))).map(res ->
                ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, res.getId().toString()))
                    .body(res)
            );
        });
    }

    /**
     * {@code GET  /library-entries} : get all the Library Entries.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Library Entries in body.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<List<LibraryEntryDTO>> getAllLibraryEntries(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all LibraryEntries");
        if (eagerload) {
            return libraryEntryService.findAllWithEagerRelationships().collectList();
        } else {
            return libraryEntryService.findAll().collectList();
        }
    }

    /**
     * {@code GET  /library-entries} : get all the Library Entries as a stream.
     * @return the {@link Flux} of Library Entries.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_NDJSON_VALUE)
    public Flux<LibraryEntryDTO> getAllLibraryEntriesAsStream() {
        LOG.debug("REST request to get all LibraryEntries as a stream");
        return libraryEntryService.findAll();
    }

    /**
     * {@code GET  /library-entries/:id} : get the "id" libraryEntry.
     *
     * @param id the id of the libraryEntryDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the libraryEntryDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<LibraryEntryDTO>> getLibraryEntry(@PathVariable("id") Long id) {
        LOG.debug("REST request to get LibraryEntry : {}", id);
        Mono<LibraryEntryDTO> libraryEntryDTO = libraryEntryService.findOne(id);
        return ResponseUtil.wrapOrNotFound(libraryEntryDTO);
    }

    /**
     * {@code DELETE  /library-entries/:id} : delete the "id" libraryEntry.
     *
     * @param id the id of the libraryEntryDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteLibraryEntry(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete LibraryEntry : {}", id);
        return libraryEntryService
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
