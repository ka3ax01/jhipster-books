package kz.kutuphane.repository;

import kz.kutuphane.domain.Book;
import kz.kutuphane.domain.criteria.BookCriteria;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.convert.R2dbcConverter;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.r2dbc.dialect.R2dbcDialect;
import org.springframework.data.relational.core.query.Criteria;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tech.jhipster.service.CriteriaBuilder;

/**
 * Spring Data R2DBC custom repository implementation for the Book entity.
 */
@SuppressWarnings("unused")
class BookRepositoryInternalImpl extends AbstractR2dbcRepository<Book, Long> implements BookRepositoryInternal {

    public BookRepositoryInternalImpl(R2dbcEntityTemplate template, R2dbcConverter converter, R2dbcDialect dialect) {
        super(Book.class, template, converter, dialect);
    }

    @Override
    public Flux<Book> findByCriteria(BookCriteria criteria, Pageable page) {
        return findAllBy(buildCriteria(criteria), page);
    }

    @Override
    public Mono<Long> countByCriteria(BookCriteria criteria) {
        return countBy(buildCriteria(criteria));
    }

    private Criteria buildCriteria(BookCriteria criteria) {
        CriteriaBuilder builder = new CriteriaBuilder();
        if (criteria != null) {
            if (criteria.getId() != null) {
                builder.buildFilterCriteriaForField(criteria.getId(), "id");
            }
            if (criteria.getTitle() != null) {
                builder.buildFilterCriteriaForField(criteria.getTitle(), "title");
            }
            if (criteria.getAuthor() != null) {
                builder.buildFilterCriteriaForField(criteria.getAuthor(), "author");
            }
            if (criteria.getPrice() != null) {
                builder.buildFilterCriteriaForField(criteria.getPrice(), "price");
            }
            if (criteria.getDescription() != null) {
                builder.buildFilterCriteriaForField(criteria.getDescription(), "description");
            }
            if (criteria.getPublishedDate() != null) {
                builder.buildFilterCriteriaForField(criteria.getPublishedDate(), "publishedDate");
            }
            if (criteria.getUrl() != null) {
                builder.buildFilterCriteriaForField(criteria.getUrl(), "url");
            }
        }
        return builder.buildCriteria();
    }
}
