package vn.iotstar;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.product.ProductService;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.entity.User;

@SpringBootTest
@Transactional
class ProductServiceTest {
    @Autowired ProductService products;
    @Autowired UserRepository users;
    @Autowired RoleRepository roles;

    @Test void ownerCanManageOwnProductsAndAdminCanSeeAll() {
        var role = roles.findByNameIgnoreCase("USER").orElseThrow();
        users.save(new User("other", "other@iotstar.local", "unused", "Khác", role));
        var product = products.create("user@iotstar.local", "Hạt cà phê", "Rang vừa", new BigDecimal("120000"));
        assertEquals(1, products.list("user@iotstar.local", "cà phê", 0, 10).getTotalElements());
        assertEquals(1, products.list("admin@iotstar.local", "", 0, 10).getTotalElements());
        assertThrows(org.springframework.security.access.AccessDeniedException.class,
            () -> products.update("other@iotstar.local", product.id(), "Đổi tên", "", BigDecimal.ONE));
        products.update("user@iotstar.local", product.id(), "Cà phê mới", "", new BigDecimal("130000"));
        assertEquals("Cà phê mới", products.find("user@iotstar.local", product.id()).name());
    }
}
