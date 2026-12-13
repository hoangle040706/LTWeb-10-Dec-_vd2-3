package vn.iotstar.product;

import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.entity.User;
import vn.iotstar.repository.UserRepository;

@Service
@Transactional
public class ProductService {
    private final ProductRepository products;
    private final UserRepository users;
    private final ProductMapper mapper;
    public ProductService(ProductRepository products, UserRepository users, ProductMapper mapper) {
        this.products = products; this.users = users; this.mapper = mapper;
    }
    public ProductDTO create(String actorEmail, String name, String description, BigDecimal price) {
        User actor = actor(actorEmail);
        validate(name, description, price);
        return mapper.toDto(products.save(mapper.toEntity(new ProductDTO(null, name.trim(), trim(description), price, null, actor.getId(), actor.getFullName()), actor)));
    }
    @Transactional(readOnly = true)
    public Page<ProductDTO> list(String actorEmail, String term, int page, int size) {
        User actor = actor(actorEmail);
        Long ownerId = isAdmin(actor) ? null : actor.getId();
        return products.search(ownerId, term == null ? "" : term.trim(), PageRequest.of(Math.max(0, page), Math.clamp(size, 1, 50)))
            .map(mapper::toDto);
    }
    @Transactional(readOnly = true)
    public ProductDTO find(String actorEmail, Long id) { return mapper.toDto(authorized(actor(actorEmail), id)); }
    public ProductDTO update(String actorEmail, Long id, String name, String description, BigDecimal price) {
        Product product = authorized(actor(actorEmail), id);
        validate(name, description, price);
        mapper.updateEntity(new ProductDTO(id, name.trim(), trim(description), price, product.getImageUrl(), product.getOwner().getId(), product.getOwner().getFullName()), product);
        return mapper.toDto(product);
    }
    public void delete(String actorEmail, Long id) { products.delete(authorized(actor(actorEmail), id)); }
    public void setImage(String actorEmail, Long id, String url) { authorized(actor(actorEmail), id).setImageUrl(url); }
    private Product authorized(User actor, Long id) {
        Product product = products.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm"));
        if (!isAdmin(actor) && !product.getOwner().getId().equals(actor.getId())) throw new AccessDeniedException("Không có quyền quản lý sản phẩm này");
        return product;
    }
    private User actor(String email) { return users.findByEmailIgnoreCase(email).orElseThrow(() -> new AccessDeniedException("Tài khoản không hợp lệ")); }
    private boolean isAdmin(User user) { return "ADMIN".equals(user.getRole().getName()); }
    private void validate(String name, String description, BigDecimal price) {
        if (name == null || name.isBlank() || name.length() > 150) throw new IllegalArgumentException("Tên sản phẩm phải có 1–150 ký tự");
        if (description != null && description.length() > 2000) throw new IllegalArgumentException("Mô tả tối đa 2000 ký tự");
        if (price == null || price.signum() < 0 || price.precision() > 12 || price.scale() > 2) throw new IllegalArgumentException("Giá sản phẩm không hợp lệ");
    }
    private String trim(String text) { return text == null ? "" : text.trim(); }
}
