package kz.kutuphane.repository;

import kz.kutuphane.domain.Shelf;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the Shelf entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ShelfRepository extends ReactiveCrudRepository<Shelf, Long>, ShelfRepositoryInternal {
    @Override
    Mono<Shelf> findOneWithEagerRelationships(Long id);

    @Override
    Flux<Shelf> findAllWithEagerRelationships();

    @Override
    Flux<Shelf> findAllWithEagerRelationships(Pageable page);

    @Query("SELECT * FROM shelf entity WHERE entity.user_id = :id")
    Flux<Shelf> findByUser(Long id);

    @Query("SELECT * FROM shelf entity WHERE entity.id = :shelfId AND entity.user_id = :userId")
    Mono<Shelf> findByIdAndUserId(Long shelfId, Long userId);

    @Query("SELECT * FROM shelf WHERE id = :shelfId AND user_id = :userId FOR UPDATE")
    Mono<Shelf> findByIdAndUserIdForUpdate(Long shelfId, Long userId);

    @Query("SELECT COUNT(*) FROM shelf WHERE user_id = :userId")
    Mono<Long> countByUserId(Long userId);

    @Query("SELECT s.* FROM shelf s JOIN rel_shelf__library_entry r ON s.id = r.shelf_id WHERE r.library_entry_id = :id")
    Flux<Shelf> findByLibraryEntry(Long id);

    @Modifying
    @Query("UPDATE shelf SET name = :name WHERE id = :shelfId AND user_id = :userId")
    Mono<Integer> rename(Long shelfId, Long userId, String name);

    @Modifying
    @Query(
        """
        INSERT INTO rel_shelf__library_entry (shelf_id, library_entry_id)
        SELECT s.id, e.id FROM shelf s JOIN library_entry e ON e.user_id = s.user_id
        WHERE s.id = :shelfId AND s.user_id = :userId AND e.id = :entryId
          AND NOT EXISTS (
              SELECT 1 FROM rel_shelf__library_entry r WHERE r.shelf_id = s.id AND r.library_entry_id = e.id
          )
        """
    )
    Mono<Integer> addEntry(Long shelfId, Long userId, Long entryId);

    @Modifying
    @Query("DELETE FROM rel_shelf__library_entry WHERE shelf_id = :shelfId AND library_entry_id = :entryId")
    Mono<Integer> removeEntry(Long shelfId, Long entryId);

    @Query("SELECT * FROM shelf entity WHERE entity.user_id IS NULL")
    Flux<Shelf> findAllWhereUserIsNull();

    @Override
    <S extends Shelf> Mono<S> save(S entity);

    @Override
    Flux<Shelf> findAll();

    @Override
    Mono<Shelf> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface ShelfRepositoryInternal {
    <S extends Shelf> Mono<S> save(S entity);

    Mono<Void> deleteById(Long id);

    Flux<Shelf> findAllByUserId(Long userId, Pageable pageable);

    Flux<Shelf> findAllBy(Pageable pageable);

    Flux<Shelf> findAll();

    Mono<Shelf> findById(Long id);

    Mono<Shelf> findOneWithEagerRelationships(Long id);

    Flux<Shelf> findAllWithEagerRelationships();

    Flux<Shelf> findAllWithEagerRelationships(Pageable page);
}
