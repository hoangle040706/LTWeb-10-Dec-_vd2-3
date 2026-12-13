package vn.iotstar.product;

import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import vn.iotstar.entity.User;

@Entity
@Table(name = "products")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Nationalized
    @Column(nullable = false, length = 150) private String name;
    @Nationalized
    @Column(length = 2000) private String description;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal price;
    @Column(length = 500) private String imageUrl;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false) private User owner;
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    protected Product() {}
    Product(String name, String description, BigDecimal price, User owner) {
        this.name = name; this.description = description; this.price = price; this.owner = owner;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public String getImageUrl() { return imageUrl; }
    public User getOwner() { return owner; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setPrice(BigDecimal price) { this.price = price; }
    void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
