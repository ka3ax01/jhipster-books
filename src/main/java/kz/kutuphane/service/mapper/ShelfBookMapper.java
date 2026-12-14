package kz.kutuphane.service.mapper;

import kz.kutuphane.domain.LibraryEntry;
import kz.kutuphane.domain.Shelf;
import kz.kutuphane.domain.ShelfBook;
import kz.kutuphane.service.dto.LibraryEntryDTO;
import kz.kutuphane.service.dto.ShelfBookDTO;
import kz.kutuphane.service.dto.ShelfDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ShelfBook} and its DTO {@link ShelfBookDTO}.
 */
@Mapper(componentModel = "spring")
public interface ShelfBookMapper extends EntityMapper<ShelfBookDTO, ShelfBook> {
    @Mapping(target = "shelf", source = "shelf", qualifiedByName = "shelfName")
    @Mapping(target = "libraryEntry", source = "libraryEntry", qualifiedByName = "libraryEntryId")
    ShelfBookDTO toDto(ShelfBook s);

    @Named("shelfName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ShelfDTO toDtoShelfName(Shelf shelf);

    @Named("libraryEntryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LibraryEntryDTO toDtoLibraryEntryId(LibraryEntry libraryEntry);
}
