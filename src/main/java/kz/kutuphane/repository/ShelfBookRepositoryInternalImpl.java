package kz.kutuphane.repository;

import java.util.List;
import java.util.Map;
import kz.kutuphane.domain.LibraryEntry;
import kz.kutuphane.domain.Shelf;
import kz.kutuphane.domain.ShelfBook;
import org.springframework.data.r2dbc.convert.R2dbcConverter;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.r2dbc.dialect.R2dbcDialect;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC custom repository implementation for the ShelfBook entity.
 */
@SuppressWarnings("unused")
class ShelfBookRepositoryInternalImpl extends AbstractR2dbcRepository<ShelfBook, Long> implements ShelfBookRepositoryInternal {

    private static final String SELECT_WITH_RELATIONS_SQL =
        "SELECT e.* FROM shelf_book e" + " LEFT JOIN shelf shelf ON e.shelf_id = shelf.id";

    // The clients sort by the related entity display field, with the entity id as secondary sort.
    private static final Map<String, String> SORT_COLUMNS = Map.ofEntries(
        Map.entry("id", "e.id"),
        Map.entry("shelf.id", "shelf.id"),
        Map.entry("shelf.name", "shelf.name"),
        Map.entry("libraryEntry.id", "e.library_entry_id")
    );

    public ShelfBookRepositoryInternalImpl(R2dbcEntityTemplate template, R2dbcConverter converter, R2dbcDialect dialect) {
        super(ShelfBook.class, template, converter, dialect);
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
    protected Mono<List<ShelfBook>> populateRelationships(List<ShelfBook> entities) {
        reference(entities, ShelfBook::getLibraryEntryId, LibraryEntry::new, LibraryEntry::setId, ShelfBook::setLibraryEntry);
        return Mono.just(entities).flatMap(populated ->
            populate(populated, ShelfBook::getShelfId, Shelf.class, Shelf::getId, ShelfBook::setShelf)
        );
    }
}
