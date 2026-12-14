package kz.kutuphane.service.mapper;

import kz.kutuphane.domain.Book;
import kz.kutuphane.domain.LibraryEntry;
import kz.kutuphane.domain.User;
import kz.kutuphane.service.dto.BookDTO;
import kz.kutuphane.service.dto.LibraryEntryDTO;
import kz.kutuphane.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link LibraryEntry} and its DTO {@link LibraryEntryDTO}.
 */
@Mapper(componentModel = "spring")
public interface LibraryEntryMapper extends EntityMapper<LibraryEntryDTO, LibraryEntry> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    @Mapping(target = "book", source = "book", qualifiedByName = "bookTitle")
    LibraryEntryDTO toDto(LibraryEntry s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("bookTitle")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "title", source = "title")
    BookDTO toDtoBookTitle(Book book);
}
