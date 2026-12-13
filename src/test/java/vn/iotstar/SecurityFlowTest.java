package vn.iotstar;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.auth.DemoOtpDelivery;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.product.ProductRepository;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:iotstar;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class SecurityFlowTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired RoleRepository roles;
    @Autowired PasswordEncoder encoder;
    @Autowired DemoOtpDelivery delivery;
    @Autowired ProductRepository products;

    @BeforeEach
    void setUp() {
        products.deleteAll();
        users.deleteAll();
        Role role = roles.findByNameIgnoreCase("USER").orElseGet(() -> roles.save(new Role("USER")));
        Role adminRole = roles.findByNameIgnoreCase("ADMIN").orElseGet(() -> roles.save(new Role("ADMIN")));
        users.save(new User("student@example.com", encoder.encode("password123"), "Sinh viên", role));
        users.save(new User("admin@example.com", encoder.encode("password123"), "Quản trị viên", adminRole));
        User disabled = new User("locked@example.com", encoder.encode("password123"), "Đã khóa", role);
        disabled.setEnabled(false);
        users.save(disabled);
    }

    @Test void loginAndHeader() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Đăng nhập")));
        var result = mvc.perform(post("/login").with(csrf()).param("login", "student@example.com").param("password", "password123"))
            .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/")).andReturn();
        var session = (MockHttpSession) result.getRequest().getSession(false);
        mvc.perform(get("/").session(session))
            .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Sinh viên")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("avatar.svg")));
        mvc.perform(get("/dashboard").session(session)).andExpect(status().isForbidden());
    }

    @Test void acceptsUsernameAsLogin() throws Exception {
        mvc.perform(post("/login").with(csrf()).param("login", "student").param("password", "password123"))
            .andExpect(redirectedUrl("/"));
    }

    @Test void registrationPagesAndOtpFormWork() throws Exception {
        mvc.perform(get("/register")).andExpect(status().isOk());
        mvc.perform(get("/forgot-password")).andExpect(status().isOk());
        mvc.perform(get("/reset-password").param("email", "new@example.com")).andExpect(status().isOk());
        mvc.perform(post("/register").with(csrf()).param("username", "newuser")
                .param("email", "new@example.com").param("fullName", "Người mới")
                .param("password", "initial123"))
            .andExpect(redirectedUrl("/verify-otp?email=new%40example.com"));
        mvc.perform(get("/verify-otp").param("email", "new@example.com")).andExpect(status().isOk());
        mvc.perform(post("/verify-otp").with(csrf()).param("email", "new@example.com")
                .param("code", delivery.lastCode("new@example.com")))
            .andExpect(redirectedUrl("/login"));
    }

    @Test void productAndAdminPagesRenderWithCorrectPermissions() throws Exception {
        mvc.perform(get("/products").with(user("student@example.com").roles("USER")))
            .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Sản phẩm")));
        mvc.perform(get("/products/new").with(user("student@example.com").roles("USER")))
            .andExpect(status().isOk());
        mvc.perform(post("/products").with(user("student@example.com").roles("USER")).with(csrf())
                .param("name","Cà phê").param("description","Rang vừa").param("price","120000"))
            .andExpect(redirectedUrl("/products"));
        mvc.perform(get("/products").with(user("student@example.com").roles("USER")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Cà phê")));
        var created = products.findAll().getFirst();
        mvc.perform(get("/products/" + created.getId() + "/edit").with(user("locked@example.com").roles("USER")))
            .andExpect(status().isForbidden());
        mvc.perform(get("/admin/users").with(user("student@example.com").roles("USER")))
            .andExpect(status().isForbidden());
        mvc.perform(get("/admin/users").with(user("admin@example.com").roles("ADMIN")))
            .andExpect(status().isOk());
        Long studentId=users.findByEmailIgnoreCase("student@example.com").orElseThrow().getId();
        mvc.perform(get("/admin/users/" + studentId + "/edit").with(user("admin@example.com").roles("ADMIN")))
            .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"username\"")));
        mvc.perform(post("/admin/users/" + studentId).with(user("admin@example.com").roles("ADMIN")).with(csrf())
                .param("username","studentnew").param("email","studentnew@example.com")
                .param("fullName","Sinh viên mới").param("roleName","USER").param("enabled","true"))
            .andExpect(redirectedUrl("/admin/users"));
        org.junit.jupiter.api.Assertions.assertTrue(users.existsByEmailIgnoreCase("studentnew@example.com"));
    }

    @Test void rejectsInvalidAndDisabledUsers() throws Exception {
        mvc.perform(post("/login").with(csrf()).param("login", "student@example.com").param("password", "wrong"))
            .andExpect(redirectedUrl("/login?error"));
        mvc.perform(post("/login").with(csrf()).param("login", "locked@example.com").param("password", "password123"))
            .andExpect(redirectedUrl("/login?error"));
    }

    @Test void adminAccessAndCsrf() throws Exception {
        mvc.perform(get("/dashboard")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/dashboard").with(user("student@example.com").roles("USER"))).andExpect(status().isForbidden());
        var login = mvc.perform(post("/login").with(csrf()).param("login", "admin@example.com").param("password", "password123"))
            .andExpect(redirectedUrl("/")).andReturn();
        var session = (MockHttpSession) login.getRequest().getSession(false);
        mvc.perform(get("/dashboard").session(session)).andExpect(status().isOk());
        mvc.perform(post("/login").param("login", "student@example.com").param("password", "password123"))
            .andExpect(status().isForbidden());
        mvc.perform(post("/logout").with(user("student@example.com").roles("USER")).with(csrf()))
            .andExpect(redirectedUrl("/login?logout"));
    }
}
