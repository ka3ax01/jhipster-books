package kz.kutuphane.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import kz.kutuphane.domain.enumeration.ReadingStatus;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A LibraryEntry.
 */
@Table("library_entry")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class LibraryEntry implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Column("id")
    private Long id;

    @NotNull
    @Column("status")
    private ReadingStatus status;

    @NotNull
    @Column("favorite")
    private Boolean favorite;

    @org.springframework.data.annotation.Transient
    private User user;

    @org.springframework.data.annotation.Transient
    private Book book;

    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "user", "libraryEntries" }, allowSetters = true)
    private Set<Shelf> shelves = new HashSet<>();

    @Column("user_id")
    private Long userId;

    @Column("book_id")
    private Long bookId;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public LibraryEntry id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ReadingStatus getStatus() {
        return this.status;
    }

    public LibraryEntry status(ReadingStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(ReadingStatus status) {
        this.status = status;
    }

    public Boolean getFavorite() {
        return this.favorite;
    }

    public LibraryEntry favorite(Boolean favorite) {
        this.setFavorite(favorite);
        return this;
    }

    public void setFavorite(Boolean favorite) {
        this.favorite = favorite;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
        this.userId = user != null ? user.getId() : null;
    }

    public LibraryEntry user(User user) {
        this.setUser(user);
        return this;
    }

    public Book getBook() {
        return this.book;
    }

    public void setBook(Book book) {
        this.book = book;
        this.bookId = book != null ? book.getId() : null;
    }

    public LibraryEntry book(Book book) {
        this.setBook(book);
        return this;
    }

    public Set<Shelf> getShelves() {
        return this.shelves;
    }

    public void setShelves(Set<Shelf> shelves) {
        if (this.shelves != null) {
            this.shelves.forEach(i -> i.removeLibraryEntry(this));
        }
        if (shelves != null) {
            shelves.forEach(i -> i.addLibraryEntry(this));
        }
        this.shelves = shelves;
    }

    public LibraryEntry shelves(Set<Shelf> shelves) {
        this.setShelves(shelves);
        return this;
    }

    public LibraryEntry addShelf(Shelf shelf) {
        this.shelves.add(shelf);
        shelf.getLibraryEntries().add(this);
        return this;
    }

    public LibraryEntry removeShelf(Shelf shelf) {
        this.shelves.remove(shelf);
        shelf.getLibraryEntries().remove(this);
        return this;
    }

    public Long getUserId() {
        return this.userId;
    }

    public void setUserId(Long user) {
        this.userId = user;
    }

    public Long getBookId() {
        return this.bookId;
    }

    public void setBookId(Long book) {
        this.bookId = book;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LibraryEntry)) {
            return false;
        }
        return getId() != null && getId().equals(((LibraryEntry) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LibraryEntry{" +
            "id=" + getId() +
            ", status='" + getStatus() + "'" +
            ", favorite='" + getFavorite() + "'" +
            "}";
    }
}
