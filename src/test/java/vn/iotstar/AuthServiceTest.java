package vn.iotstar;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.auth.AuthService;
import vn.iotstar.auth.DemoOtpDelivery;
import vn.iotstar.repository.UserRepository;

@SpringBootTest
@Transactional
class AuthServiceTest {
    @Autowired AuthService auth;
    @Autowired DemoOtpDelivery delivery;
    @Autowired UserRepository users;

    @Test void registerNeedsOtpAndCanResetPassword() {
        auth.register("newuser", "new@example.com", "Người mới", "initial123");
        var account = users.findByEmailIgnoreCase("new@example.com").orElseThrow();
        assertFalse(account.isEnabled());
        assertTrue(auth.verifyRegistration("new@example.com", delivery.lastCode("new@example.com")));
        assertTrue(account.isEnabled());
        auth.forgotPassword("new@example.com");
        assertTrue(auth.resetPassword("new@example.com", delivery.lastCode("new@example.com"), "changed123"));
        assertFalse(account.getPassword().equals("changed123"));
    }

    @Test void rejectsDuplicateUsername() {
        auth.register("twice", "first@example.com", "One", "initial123");
        assertThrows(IllegalArgumentException.class, () ->
            auth.register("twice", "second@example.com", "Two", "initial123"));
    }
}
