package kz.kutuphane.service;

import kz.kutuphane.service.dto.LibraryEntryDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Interface for managing {@link kz.kutuphane.domain.LibraryEntry}.
 */
public interface LibraryEntryService {
    /**
     * Save a libraryEntry.
     *
     * @param libraryEntryDTO the entity to save.
     * @return the persisted entity.
     */
    Mono<LibraryEntryDTO> save(LibraryEntryDTO libraryEntryDTO);

    /**
     * Updates a libraryEntry.
     *
     * @param libraryEntryDTO the entity to update.
     * @return the persisted entity.
     */
    Mono<LibraryEntryDTO> update(LibraryEntryDTO libraryEntryDTO);

    /**
     * Partially updates a libraryEntry.
     *
     * @param libraryEntryDTO the entity to update partially.
     * @return the persisted entity.
     */
    Mono<LibraryEntryDTO> partialUpdate(LibraryEntryDTO libraryEntryDTO);

    /**
     * Get all the libraryEntries.
     *
     * @return the list of entities.
     */
    Flux<LibraryEntryDTO> findAll();

    /**
     * Get all the libraryEntries with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    Flux<LibraryEntryDTO> findAllWithEagerRelationships();

    /**
     * Returns the number of libraryEntries available.
     * @return the number of entities in the database.
     *
     */
    Mono<Long> countAll();

    /**
     * Get the "id" libraryEntry.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Mono<LibraryEntryDTO> findOne(Long id);

    /**
     * Delete the "id" libraryEntry.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    Mono<Void> delete(Long id);
}
