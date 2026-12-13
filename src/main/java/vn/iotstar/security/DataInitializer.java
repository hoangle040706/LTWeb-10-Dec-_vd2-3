package vn.iotstar.security;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner initData(RoleRepository roles, UserRepository users, PasswordEncoder encoder, Environment env) {
        return args -> {
            Role userRole = roles.findByNameIgnoreCase("USER").orElseGet(() -> roles.save(new Role("USER")));
            Role adminRole = roles.findByNameIgnoreCase("ADMIN").orElseGet(() -> roles.save(new Role("ADMIN")));
            if (env.acceptsProfiles(Profiles.of("full", "sqlserver"))) {
                String email = env.getProperty("ADMIN_EMAIL");
                String password = env.getProperty("ADMIN_PASSWORD");
                if (email != null && !email.isBlank() && password != null && !password.isBlank()
                        && !users.existsByEmailIgnoreCase(email)) {
                    users.save(new User(email.trim().toLowerCase(), encoder.encode(password), "System Administrator", adminRole));
                }
            } else {
                if (!users.existsByEmailIgnoreCase("admin@iotstar.local")) {
                    User admin = new User("admin", "admin@iotstar.local", encoder.encode("admin123"), "Quản trị viên", adminRole);
                    admin.setImages("/images/admin-avatar.svg");
                    users.save(admin);
                }
                if (!users.existsByEmailIgnoreCase("user@iotstar.local")) {
                    User member = new User("user", "user@iotstar.local", encoder.encode("user123"), "Người dùng", userRole);
                    member.setImages("/images/user-avatar.svg");
                    users.save(member);
                }
            }
        };
    }
}
