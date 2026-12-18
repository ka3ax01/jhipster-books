package kz.kutuphane.service.mapper;

import java.util.Set;
import java.util.stream.Collectors;
import kz.kutuphane.domain.Book;
import kz.kutuphane.domain.LibraryEntry;
import kz.kutuphane.domain.Shelf;
import kz.kutuphane.domain.User;
import kz.kutuphane.service.dto.BookDTO;
import kz.kutuphane.service.dto.LibraryEntryDTO;
import kz.kutuphane.service.dto.ShelfDTO;
import kz.kutuphane.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link LibraryEntry} and its DTO {@link LibraryEntryDTO}.
 */
@Mapper(componentModel = "spring")
public interface LibraryEntryMapper extends EntityMapper<LibraryEntryDTO, LibraryEntry> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    @Mapping(target = "book", source = "book", qualifiedByName = "bookTitle")
    @Mapping(target = "shelves", source = "shelves", qualifiedByName = "shelfNameSet")
    LibraryEntryDTO toDto(LibraryEntry s);

    @Mapping(target = "shelves", ignore = true)
    @Mapping(target = "removeShelf", ignore = true)
    LibraryEntry toEntity(LibraryEntryDTO libraryEntryDTO);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("bookTitle")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "title", source = "title")
    @Mapping(target = "url", source = "url")
    BookDTO toDtoBookTitle(Book book);

    @Named("shelfName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ShelfDTO toDtoShelfName(Shelf shelf);

    @Named("shelfNameSet")
    default Set<ShelfDTO> toDtoShelfNameSet(Set<Shelf> shelf) {
        return shelf.stream().map(this::toDtoShelfName).collect(Collectors.toSet());
    }
}
