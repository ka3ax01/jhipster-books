package kz.kutuphane.repository;

import kz.kutuphane.domain.Book;
import kz.kutuphane.domain.criteria.BookCriteria;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the Book entity.
 */
@SuppressWarnings("unused")
@Repository
public interface BookRepository extends ReactiveCrudRepository<Book, Long>, BookRepositoryInternal {
    Flux<Book> findAllBy(Pageable pageable);

    @Override
    <S extends Book> Mono<S> save(S entity);

    @Override
    Flux<Book> findAll();

    @Override
    Mono<Book> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface BookRepositoryInternal {
    Flux<Book> findByCriteria(BookCriteria criteria, Pageable pageable);

    Mono<Long> countByCriteria(BookCriteria criteria);
}
