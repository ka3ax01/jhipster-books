package kz.kutuphane.service.mapper;

import java.util.Set;
import java.util.stream.Collectors;
import kz.kutuphane.domain.LibraryEntry;
import kz.kutuphane.domain.Shelf;
import kz.kutuphane.domain.User;
import kz.kutuphane.service.dto.LibraryEntryDTO;
import kz.kutuphane.service.dto.ShelfDTO;
import kz.kutuphane.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Shelf} and its DTO {@link ShelfDTO}.
 */
@Mapper(componentModel = "spring")
public interface ShelfMapper extends EntityMapper<ShelfDTO, Shelf> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    @Mapping(target = "libraryEntries", source = "libraryEntries", qualifiedByName = "libraryEntryIdSet")
    ShelfDTO toDto(Shelf s);

    @Mapping(target = "removeLibraryEntry", ignore = true)
    Shelf toEntity(ShelfDTO shelfDTO);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("libraryEntryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "book.id", source = "bookId")
    LibraryEntryDTO toDtoLibraryEntryId(LibraryEntry libraryEntry);

    @Named("libraryEntryIdSet")
    default Set<LibraryEntryDTO> toDtoLibraryEntryIdSet(Set<LibraryEntry> libraryEntry) {
        return libraryEntry.stream().map(this::toDtoLibraryEntryId).collect(Collectors.toSet());
    }
}
