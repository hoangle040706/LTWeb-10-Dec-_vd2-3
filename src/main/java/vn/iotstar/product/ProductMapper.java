package vn.iotstar.product;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import vn.iotstar.entity.User;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    @Mapping(target = "ownerId", source = "owner.id")
    @Mapping(target = "ownerName", source = "owner.fullName")
    ProductDTO toDto(Product product);
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "imageUrl", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntity(ProductDTO dto, @MappingTarget Product product);
    default Product toEntity(ProductDTO dto, User owner) {
        return new Product(dto.name(), dto.description(), dto.price(), owner);
    }
}
