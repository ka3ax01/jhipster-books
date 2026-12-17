package kz.kutuphane.repository;

import java.util.List;
import java.util.Map;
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
 * Spring Data R2DBC custom repository implementation for the Shelf entity.
 */
@SuppressWarnings("unused")
class ShelfRepositoryInternalImpl extends AbstractR2dbcRepository<Shelf, Long> implements ShelfRepositoryInternal {

    private static final String SELECT_WITH_RELATIONS_SQL =
        "SELECT e.* FROM shelf e" + " LEFT JOIN jhi_user e_user ON e.user_id = e_user.id";

    // The clients sort by the related entity display field, with the entity id as secondary sort.
    private static final Map<String, String> SORT_COLUMNS = Map.ofEntries(
        Map.entry("id", "e.id"),
        Map.entry("user.id", "e_user.id"),
        Map.entry("user.login", "e_user.login")
    );

    private static final JoinTable<Shelf> LIBRARY_ENTRY_JOIN_TABLE = new JoinTable<>(
        "rel_shelf__library_entry",
        "shelf_id",
        "library_entry_id",
        shelf -> shelf.getLibraryEntries().stream().map(LibraryEntry::getId).toList()
    );

    private static final List<JoinTable<Shelf>> JOIN_TABLES = List.of(LIBRARY_ENTRY_JOIN_TABLE);

    public ShelfRepositoryInternalImpl(R2dbcEntityTemplate template, R2dbcConverter converter, R2dbcDialect dialect) {
        super(Shelf.class, template, converter, dialect);
    }

    @Override
    public Flux<Shelf> findAllByUserId(Long userId, Pageable pageable) {
        return findAllBy(Criteria.where("user_id").is(userId), pageable);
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
    protected Mono<List<Shelf>> populateRelationships(List<Shelf> entities) {
        return Mono.just(entities)
            .flatMap(populated -> populate(populated, Shelf::getUserId, User.class, User::getId, Shelf::setUser))
            .flatMap(populated ->
                populate(populated, LIBRARY_ENTRY_JOIN_TABLE, LibraryEntry.class, LibraryEntry::getId, Shelf::setLibraryEntries)
            );
    }

    @Override
    protected List<JoinTable<Shelf>> joinTables() {
        return JOIN_TABLES;
    }
}
