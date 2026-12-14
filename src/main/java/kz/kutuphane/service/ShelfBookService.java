package kz.kutuphane.service;

import kz.kutuphane.service.dto.ShelfBookDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Interface for managing {@link kz.kutuphane.domain.ShelfBook}.
 */
public interface ShelfBookService {
    /**
     * Save a shelfBook.
     *
     * @param shelfBookDTO the entity to save.
     * @return the persisted entity.
     */
    Mono<ShelfBookDTO> save(ShelfBookDTO shelfBookDTO);

    /**
     * Updates a shelfBook.
     *
     * @param shelfBookDTO the entity to update.
     * @return the persisted entity.
     */
    Mono<ShelfBookDTO> update(ShelfBookDTO shelfBookDTO);

    /**
     * Partially updates a shelfBook.
     *
     * @param shelfBookDTO the entity to update partially.
     * @return the persisted entity.
     */
    Mono<ShelfBookDTO> partialUpdate(ShelfBookDTO shelfBookDTO);

    /**
     * Get all the shelfBooks.
     *
     * @return the list of entities.
     */
    Flux<ShelfBookDTO> findAll();

    /**
     * Get all the shelfBooks with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    Flux<ShelfBookDTO> findAllWithEagerRelationships();

    /**
     * Returns the number of shelfBooks available.
     * @return the number of entities in the database.
     *
     */
    Mono<Long> countAll();

    /**
     * Get the "id" shelfBook.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Mono<ShelfBookDTO> findOne(Long id);

    /**
     * Delete the "id" shelfBook.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    Mono<Void> delete(Long id);
}
