package kz.kutuphane.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A Shelf.
 */
@Table("shelf")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Shelf implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Column("id")
    private Long id;

    @NotNull
    @Size(min = 1, max = 100)
    @Column("name")
    private String name;

    @org.springframework.data.annotation.Transient
    private User user;

    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "user", "book", "shelves" }, allowSetters = true)
    private Set<LibraryEntry> libraryEntries = new HashSet<>();

    @Column("user_id")
    private Long userId;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Shelf id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public Shelf name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
        this.userId = user != null ? user.getId() : null;
    }

    public Shelf user(User user) {
        this.setUser(user);
        return this;
    }

    public Set<LibraryEntry> getLibraryEntries() {
        return this.libraryEntries;
    }

    public void setLibraryEntries(Set<LibraryEntry> libraryEntries) {
        this.libraryEntries = libraryEntries;
    }

    public Shelf libraryEntries(Set<LibraryEntry> libraryEntries) {
        this.setLibraryEntries(libraryEntries);
        return this;
    }

    public Shelf addLibraryEntry(LibraryEntry libraryEntry) {
        this.libraryEntries.add(libraryEntry);
        return this;
    }

    public Shelf removeLibraryEntry(LibraryEntry libraryEntry) {
        this.libraryEntries.remove(libraryEntry);
        return this;
    }

    public Long getUserId() {
        return this.userId;
    }

    public void setUserId(Long user) {
        this.userId = user;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Shelf)) {
            return false;
        }
        return getId() != null && getId().equals(((Shelf) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Shelf{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            "}";
    }
}
