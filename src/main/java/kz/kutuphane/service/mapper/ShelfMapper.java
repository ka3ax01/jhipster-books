package kz.kutuphane.service.mapper;

import kz.kutuphane.domain.Shelf;
import kz.kutuphane.domain.User;
import kz.kutuphane.service.dto.ShelfDTO;
import kz.kutuphane.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Shelf} and its DTO {@link ShelfDTO}.
 */
@Mapper(componentModel = "spring")
public interface ShelfMapper extends EntityMapper<ShelfDTO, Shelf> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    ShelfDTO toDto(Shelf s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
