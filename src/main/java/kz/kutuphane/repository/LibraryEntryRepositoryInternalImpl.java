package kz.kutuphane.repository;

import java.util.List;
import java.util.Map;
import kz.kutuphane.domain.Book;
import kz.kutuphane.domain.LibraryEntry;
import kz.kutuphane.domain.Shelf;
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

    // Shelf owns writes. The inverse side only loads memberships for the DTO.
    private static final JoinTable<LibraryEntry> SHELF_JOIN_TABLE = new JoinTable<>(
        "rel_shelf__library_entry",
        "library_entry_id",
        "shelf_id",
        entry -> entry.getShelves().stream().map(Shelf::getId).toList()
    );

    private static final String SHELF_ENTRIES = """
     FROM library_entry e
     JOIN rel_shelf__library_entry sb ON sb.library_entry_id = e.id
     JOIN shelf s ON s.id = sb.shelf_id
     WHERE s.id = :shelfId AND s.user_id = :userId AND e.user_id = :userId
    """;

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
            .flatMap(populated -> populate(populated, LibraryEntry::getBookId, Book.class, Book::getId, LibraryEntry::setBook))
            .flatMap(populated -> populate(populated, SHELF_JOIN_TABLE, Shelf.class, Shelf::getId, LibraryEntry::setShelves));
    }

    @Override
    public Flux<LibraryEntry> findAllByShelf(Long shelfId, Long userId, Pageable pageable) {
        return db
            .sql("SELECT e.*" + SHELF_ENTRIES + " ORDER BY e.id DESC LIMIT :size OFFSET :offset")
            .bind("shelfId", shelfId)
            .bind("userId", userId)
            .bind("size", pageable.getPageSize())
            .bind("offset", pageable.getOffset())
            .map((row, metadata) -> template.getConverter().read(LibraryEntry.class, row, metadata))
            .all()
            .collectList()
            .flatMap(this::populateRelationships)
            .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Mono<Long> countByShelf(Long shelfId, Long userId) {
        return db
            .sql("SELECT COUNT(*)" + SHELF_ENTRIES)
            .bind("shelfId", shelfId)
            .bind("userId", userId)
            .map((row, metadata) -> row.get(0, Long.class))
            .one();
    }
}
