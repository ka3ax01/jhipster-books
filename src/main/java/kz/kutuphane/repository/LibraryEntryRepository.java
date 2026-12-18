package kz.kutuphane.repository;

import kz.kutuphane.domain.LibraryEntry;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the LibraryEntry entity.
 */
@SuppressWarnings("unused")
@Repository
public interface LibraryEntryRepository extends ReactiveCrudRepository<LibraryEntry, Long>, LibraryEntryRepositoryInternal {
    @Override
    Mono<LibraryEntry> findOneWithEagerRelationships(Long id);

    @Override
    Flux<LibraryEntry> findAllWithEagerRelationships();

    @Override
    Flux<LibraryEntry> findAllWithEagerRelationships(Pageable page);

    @Query("SELECT * FROM library_entry entity WHERE entity.user_id = :id")
    Flux<LibraryEntry> findByUser(Long id);

    @Query("SELECT * FROM library_entry entity WHERE entity.user_id IS NULL")
    Flux<LibraryEntry> findAllWhereUserIsNull();

    @Query("SELECT * FROM library_entry entity WHERE entity.book_id = :id")
    Flux<LibraryEntry> findByBook(Long id);

    @Query("SELECT * FROM library_entry entity WHERE entity.book_id = :book_id and entity.user_id = :user_id")
    Mono<LibraryEntry> findByBookIdAndUserId(long book_id, long user_id);

    // Serialize first-time additions even when the same book is added to two different shelves.
    @Query("SELECT id FROM jhi_user WHERE id = :userId FOR UPDATE")
    Mono<Long> lockLibraryOwner(Long userId);

    @Query("SELECT * FROM library_entry entity WHERE entity.book_id IS NULL")
    Flux<LibraryEntry> findAllWhereBookIsNull();

    @Modifying
    @Query(
        """
            UPDATE library_entry
            SET status = :status
            WHERE id = :entryId AND user_id = :userId
        """
    )
    Mono<Integer> updateStatus(long entryId, long userId, String status);

    @Modifying
    @Query("UPDATE library_entry SET favorite = :favorite WHERE id = :entryId AND user_id = :userId")
    Mono<Integer> updateFavorite(long entryId, long userId, boolean favorite);

    @Modifying
    @Query(
        "DELETE FROM rel_shelf__library_entry WHERE library_entry_id IN (SELECT id FROM library_entry WHERE id = :entryId AND user_id = :userId)"
    )
    Mono<Integer> removeFromShelves(long entryId, long userId);

    @Modifying
    @Query("DELETE FROM rel_shelf__library_entry WHERE library_entry_id = :entryId")
    Mono<Integer> removeAllShelfLinks(Long entryId);

    @Modifying
    @Query("DELETE FROM library_entry WHERE id = :entryId AND user_id = :userId")
    Mono<Integer> removeEntry(long entryId, long userId);

    @Override
    <S extends LibraryEntry> Mono<S> save(S entity);

    @Override
    Flux<LibraryEntry> findAll();

    @Override
    Mono<LibraryEntry> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface LibraryEntryRepositoryInternal {
    Flux<LibraryEntry> findAllByShelf(Long shelfId, Long userId, Pageable pageable);

    Mono<Long> countByShelf(Long shelfId, Long userId);

    Flux<LibraryEntry> findAllBy(Criteria criteria, Pageable pageable);

    Mono<Long> countBy(Criteria criteria);

    Flux<LibraryEntry> findAllBy(Pageable pageable);

    Flux<LibraryEntry> findAll();

    Mono<LibraryEntry> findById(Long id);

    Mono<LibraryEntry> findOneWithEagerRelationships(Long id);

    Flux<LibraryEntry> findAllWithEagerRelationships();

    Flux<LibraryEntry> findAllWithEagerRelationships(Pageable page);
}
