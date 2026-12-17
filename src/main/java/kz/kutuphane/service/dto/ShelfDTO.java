package kz.kutuphane.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * A DTO for the {@link kz.kutuphane.domain.Shelf} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ShelfDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(min = 1, max = 100)
    private String name;

    @NotNull
    private UserDTO user;

    private Set<LibraryEntryDTO> libraryEntries = new HashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    public Set<LibraryEntryDTO> getLibraryEntries() {
        return libraryEntries;
    }

    public void setLibraryEntries(Set<LibraryEntryDTO> libraryEntries) {
        this.libraryEntries = libraryEntries;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ShelfDTO)) {
            return false;
        }

        ShelfDTO shelfDTO = (ShelfDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, shelfDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ShelfDTO{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", user=" + getUser() +
            ", libraryEntries=" + getLibraryEntries() +
            "}";
    }
}
