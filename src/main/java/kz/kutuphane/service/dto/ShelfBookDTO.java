package kz.kutuphane.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link kz.kutuphane.domain.ShelfBook} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ShelfBookDTO implements Serializable {

    private Long id;

    @NotNull
    private ShelfDTO shelf;

    @NotNull
    private LibraryEntryDTO libraryEntry;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ShelfDTO getShelf() {
        return shelf;
    }

    public void setShelf(ShelfDTO shelf) {
        this.shelf = shelf;
    }

    public LibraryEntryDTO getLibraryEntry() {
        return libraryEntry;
    }

    public void setLibraryEntry(LibraryEntryDTO libraryEntry) {
        this.libraryEntry = libraryEntry;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ShelfBookDTO)) {
            return false;
        }

        ShelfBookDTO shelfBookDTO = (ShelfBookDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, shelfBookDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ShelfBookDTO{" +
            "id=" + getId() +
            ", shelf=" + getShelf() +
            ", libraryEntry=" + getLibraryEntry() +
            "}";
    }
}
