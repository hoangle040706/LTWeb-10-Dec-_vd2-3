package vn.iotstar.product;

import java.math.BigDecimal;

public record ProductDTO(Long id, String name, String description, BigDecimal price, String imageUrl, Long ownerId, String ownerName) {}
