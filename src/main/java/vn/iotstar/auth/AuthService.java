package vn.iotstar.auth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.entity.User;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.mapper.UserMapper;
import vn.iotstar.dto.UserDTO;

@Service
public class AuthService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;
    private final OtpService otp;
    private final UserMapper mapper;

    public AuthService(UserRepository users, RoleRepository roles, PasswordEncoder encoder, OtpService otp, UserMapper mapper) {
        this.users = users; this.roles = roles; this.encoder = encoder; this.otp = otp; this.mapper = mapper;
    }

    @Transactional
    public void register(String username, String email, String fullName, String password) {
        username = username == null ? "" : username.trim();
        email = email == null ? "" : email.trim().toLowerCase();
        fullName = fullName == null ? "" : fullName.trim();
        if (!username.matches("[A-Za-z0-9_]{3,50}") || !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+") || email.length() > 120)
            throw new IllegalArgumentException("Username hoặc email không hợp lệ");
        if (fullName.isBlank() || fullName.length() > 120 || password == null || password.length() < 8)
            throw new IllegalArgumentException("Họ tên hoặc mật khẩu không hợp lệ");
        if (users.existsByUsernameIgnoreCase(username) || users.existsByEmailIgnoreCase(email))
            throw new IllegalArgumentException("Username hoặc email đã tồn tại");
        var role = roles.findByNameIgnoreCase("USER").orElseThrow();
        User user = mapper.toEntity(new UserDTO(null, username, email, fullName, null, "USER", false), role, encoder.encode(password));
        users.save(user);
        otp.send(email, "REGISTER");
    }

    @Transactional
    public boolean verifyRegistration(String email, String code) {
        var account = users.findByEmailIgnoreCase(email);
        if (account.isEmpty() || account.get().isEnabled() || !otp.verify(email, code, "REGISTER")) return false;
        account.get().setEnabled(true);
        return true;
    }

    @Transactional
    public void forgotPassword(String email) {
        if (users.findByEmailIgnoreCase(email).filter(User::isEnabled).isPresent()) otp.send(email, "RESET_PASSWORD");
    }

    @Transactional
    public boolean resetPassword(String email, String code, String newPassword) {
        if (newPassword == null || newPassword.length() < 8) throw new IllegalArgumentException("Mật khẩu cần ít nhất 8 ký tự");
        var account = users.findByEmailIgnoreCase(email).filter(User::isEnabled);
        if (account.isEmpty() || !otp.verify(email, code, "RESET_PASSWORD")) return false;
        account.get().setPassword(encoder.encode(newPassword));
        return true;
    }
}
