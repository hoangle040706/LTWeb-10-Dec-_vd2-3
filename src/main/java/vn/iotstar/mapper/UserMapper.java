package vn.iotstar.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.entity.User;
import vn.iotstar.entity.Role;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "roleName", source = "role.name")
    UserDTO toDto(User user);
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntity(UserDTO dto, @MappingTarget User user);
    default User toEntity(UserDTO dto, Role role, String encodedPassword) {
        User user = new User(dto.username(), dto.email(), encodedPassword, dto.fullName(), role);
        user.setEnabled(dto.enabled());
        user.setImages(dto.images());
        return user;
    }
}
