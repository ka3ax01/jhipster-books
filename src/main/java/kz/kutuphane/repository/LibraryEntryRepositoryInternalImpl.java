package kz.kutuphane.repository;

import java.util.List;
import java.util.Map;
import kz.kutuphane.domain.Book;
import kz.kutuphane.domain.LibraryEntry;
import kz.kutuphane.domain.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.convert.R2dbcConverter;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.r2dbc.dialect.R2dbcDialect;
import org.springframework.data.relational.core.query.Criteria;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC custom repository implementation for the LibraryEntry entity.
 */
@SuppressWarnings("unused")
class LibraryEntryRepositoryInternalImpl extends AbstractR2dbcRepository<LibraryEntry, Long> implements LibraryEntryRepositoryInternal {

    private static final String SELECT_WITH_RELATIONS_SQL =
        "SELECT e.* FROM library_entry e" +
        " LEFT JOIN jhi_user e_user ON e.user_id = e_user.id" +
        " LEFT JOIN book book ON e.book_id = book.id";

    // The clients sort by the related entity display field, with the entity id as secondary sort.
    private static final Map<String, String> SORT_COLUMNS = Map.ofEntries(
        Map.entry("id", "e.id"),
        Map.entry("user.id", "e_user.id"),
        Map.entry("user.login", "e_user.login"),
        Map.entry("book.id", "book.id"),
        Map.entry("book.title", "book.title")
    );

    public LibraryEntryRepositoryInternalImpl(R2dbcEntityTemplate template, R2dbcConverter converter, R2dbcDialect dialect) {
        super(LibraryEntry.class, template, converter, dialect);
    }

    @Override
    public Flux<LibraryEntry> findAllBy(Criteria criteria, Pageable pageable) {
        return super.findAllBy(criteria, pageable);
    }

    @Override
    public Mono<Long> countBy(Criteria criteria) {
        return super.countBy(criteria);
    }

    @Override
    protected String selectWithRelationsSql() {
        return SELECT_WITH_RELATIONS_SQL;
    }

    @Override
    protected Map<String, String> sortColumns() {
        return SORT_COLUMNS;
    }

    @Override
    protected Mono<List<LibraryEntry>> populateRelationships(List<LibraryEntry> entities) {
        return Mono.just(entities)
            .flatMap(populated -> populate(populated, LibraryEntry::getUserId, User.class, User::getId, LibraryEntry::setUser))
            .flatMap(populated -> populate(populated, LibraryEntry::getBookId, Book.class, Book::getId, LibraryEntry::setBook));
    }
}
