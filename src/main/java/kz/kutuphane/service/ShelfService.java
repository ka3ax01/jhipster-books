package kz.kutuphane.service;

import kz.kutuphane.service.dto.ShelfDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Interface for managing {@link kz.kutuphane.domain.Shelf}.
 */
public interface ShelfService {
    /**
     * Save a shelf.
     *
     * @param shelfDTO the entity to save.
     * @return the persisted entity.
     */
    Mono<ShelfDTO> save(ShelfDTO shelfDTO);

    /**
     * Updates a shelf.
     *
     * @param shelfDTO the entity to update.
     * @return the persisted entity.
     */
    Mono<ShelfDTO> update(ShelfDTO shelfDTO);

    /**
     * Partially updates a shelf.
     *
     * @param shelfDTO the entity to update partially.
     * @return the persisted entity.
     */
    Mono<ShelfDTO> partialUpdate(ShelfDTO shelfDTO);

    /**
     * Get all the shelves.
     *
     * @return the list of entities.
     */
    Flux<ShelfDTO> findAll();

    /**
     * Get all the shelves with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    Flux<ShelfDTO> findAllWithEagerRelationships();

    /**
     * Returns the number of shelves available.
     * @return the number of entities in the database.
     *
     */
    Mono<Long> countAll();

    /**
     * Get the "id" shelf.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Mono<ShelfDTO> findOne(Long id);

    /**
     * Delete the "id" shelf.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    Mono<Void> delete(Long id);
}
