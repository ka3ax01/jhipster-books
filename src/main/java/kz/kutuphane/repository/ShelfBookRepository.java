package kz.kutuphane.repository;

import kz.kutuphane.domain.ShelfBook;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the ShelfBook entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ShelfBookRepository extends ReactiveCrudRepository<ShelfBook, Long>, ShelfBookRepositoryInternal {
    @Override
    Mono<ShelfBook> findOneWithEagerRelationships(Long id);

    @Override
    Flux<ShelfBook> findAllWithEagerRelationships();

    @Override
    Flux<ShelfBook> findAllWithEagerRelationships(Pageable page);

    @Query("SELECT * FROM shelf_book entity WHERE entity.shelf_id = :id")
    Flux<ShelfBook> findByShelf(Long id);

    @Query("SELECT * FROM shelf_book entity WHERE entity.shelf_id IS NULL")
    Flux<ShelfBook> findAllWhereShelfIsNull();

    @Query("SELECT * FROM shelf_book entity WHERE entity.library_entry_id = :id")
    Flux<ShelfBook> findByLibraryEntry(Long id);

    @Query("SELECT * FROM shelf_book entity WHERE entity.library_entry_id IS NULL")
    Flux<ShelfBook> findAllWhereLibraryEntryIsNull();

    @Override
    <S extends ShelfBook> Mono<S> save(S entity);

    @Override
    Flux<ShelfBook> findAll();

    @Override
    Mono<ShelfBook> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface ShelfBookRepositoryInternal {
    Flux<ShelfBook> findAllBy(Pageable pageable);

    Flux<ShelfBook> findAll();

    Mono<ShelfBook> findById(Long id);

    Mono<ShelfBook> findOneWithEagerRelationships(Long id);

    Flux<ShelfBook> findAllWithEagerRelationships();

    Flux<ShelfBook> findAllWithEagerRelationships(Pageable page);
}
