package kz.kutuphane.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A ShelfBook.
 */
@Table("shelf_book")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ShelfBook implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Column("id")
    private Long id;

    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "user" }, allowSetters = true)
    private Shelf shelf;

    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "user", "book" }, allowSetters = true)
    private LibraryEntry libraryEntry;

    @Column("shelf_id")
    private Long shelfId;

    @Column("library_entry_id")
    private Long libraryEntryId;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ShelfBook id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Shelf getShelf() {
        return this.shelf;
    }

    public void setShelf(Shelf shelf) {
        this.shelf = shelf;
        this.shelfId = shelf != null ? shelf.getId() : null;
    }

    public ShelfBook shelf(Shelf shelf) {
        this.setShelf(shelf);
        return this;
    }

    public LibraryEntry getLibraryEntry() {
        return this.libraryEntry;
    }

    public void setLibraryEntry(LibraryEntry libraryEntry) {
        this.libraryEntry = libraryEntry;
        this.libraryEntryId = libraryEntry != null ? libraryEntry.getId() : null;
    }

    public ShelfBook libraryEntry(LibraryEntry libraryEntry) {
        this.setLibraryEntry(libraryEntry);
        return this;
    }

    public Long getShelfId() {
        return this.shelfId;
    }

    public void setShelfId(Long shelf) {
        this.shelfId = shelf;
    }

    public Long getLibraryEntryId() {
        return this.libraryEntryId;
    }

    public void setLibraryEntryId(Long libraryEntry) {
        this.libraryEntryId = libraryEntry;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ShelfBook)) {
            return false;
        }
        return getId() != null && getId().equals(((ShelfBook) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ShelfBook{" +
            "id=" + getId() +
            "}";
    }
}
