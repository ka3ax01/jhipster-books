package kz.kutuphane.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import kz.kutuphane.domain.enumeration.ReadingStatus;

/**
 * A DTO for the {@link kz.kutuphane.domain.LibraryEntry} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class LibraryEntryDTO implements Serializable {

    private Long id;

    @NotNull
    private ReadingStatus status;

    @NotNull
    private Boolean favorite;

    @NotNull
    private UserDTO user;

    @NotNull
    private BookDTO book;

    private Set<ShelfDTO> shelves = new HashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ReadingStatus getStatus() {
        return status;
    }

    public void setStatus(ReadingStatus status) {
        this.status = status;
    }

    public Boolean getFavorite() {
        return favorite;
    }

    public void setFavorite(Boolean favorite) {
        this.favorite = favorite;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    public BookDTO getBook() {
        return book;
    }

    public void setBook(BookDTO book) {
        this.book = book;
    }

    public Set<ShelfDTO> getShelves() {
        return shelves;
    }

    public void setShelves(Set<ShelfDTO> shelves) {
        this.shelves = shelves;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LibraryEntryDTO)) {
            return false;
        }

        LibraryEntryDTO libraryEntryDTO = (LibraryEntryDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, libraryEntryDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LibraryEntryDTO{" +
            "id=" + getId() +
            ", status='" + getStatus() + "'" +
            ", favorite='" + getFavorite() + "'" +
            ", user=" + getUser() +
            ", book=" + getBook() +
            ", shelves=" + getShelves() +
            "}";
    }
}
