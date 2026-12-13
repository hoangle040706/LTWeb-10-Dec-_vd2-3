package vn.iotstar.admin;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.entity.User;
import vn.iotstar.mapper.UserMapper;
import vn.iotstar.product.ProductRepository;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;

@Service
@Transactional
public class AdminUserService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final ProductRepository products;
    private final UserMapper mapper;
    private final PasswordEncoder encoder;
    public AdminUserService(UserRepository users, RoleRepository roles, ProductRepository products, UserMapper mapper, PasswordEncoder encoder) {
        this.users=users; this.roles=roles; this.products=products; this.mapper=mapper; this.encoder=encoder;
    }
    @Transactional(readOnly = true)
    public Page<UserDTO> list(String q, int page) { return users.search(q == null ? "" : q.trim(), PageRequest.of(Math.max(0,page),10)).map(mapper::toDto); }
    @Transactional(readOnly = true)
    public UserDTO find(Long id) { return mapper.toDto(user(id)); }
    public UserDTO create(String username, String email, String fullName, String password, String roleName) {
        validate(username, email, fullName);
        if (password == null || password.length() < 6) throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự");
        if (users.existsByUsernameIgnoreCase(username) || users.existsByEmailIgnoreCase(email)) throw new IllegalArgumentException("Username hoặc email đã tồn tại");
        return mapper.toDto(users.save(mapper.toEntity(new UserDTO(null, username.trim(), email.trim().toLowerCase(), fullName.trim(), null, roleName, true), role(roleName), encoder.encode(password))));
    }
    public UserDTO update(Long id, String actorEmail, String username, String email, String fullName, String roleName, boolean enabled, String password) {
        User user = user(id);
        validate(username, email, fullName);
        username = username.trim(); email = email.trim().toLowerCase(); fullName = fullName.trim();
        if (!user.getUsername().equalsIgnoreCase(username) && users.existsByUsernameIgnoreCase(username))
            throw new IllegalArgumentException("Username đã tồn tại");
        if (!user.getEmail().equalsIgnoreCase(email) && users.existsByEmailIgnoreCase(email))
            throw new IllegalArgumentException("Email đã tồn tại");
        if (user.getEmail().equalsIgnoreCase(actorEmail) && !user.getEmail().equalsIgnoreCase(email))
            throw new IllegalArgumentException("Không thể đổi email của tài khoản đang đăng nhập; hãy dùng quản trị viên khác");
        if (user.getEmail().equalsIgnoreCase(actorEmail) && (!"ADMIN".equals(roleName) || !enabled))
            throw new IllegalArgumentException("Không thể tự khóa hoặc hạ quyền tài khoản đang đăng nhập");
        mapper.updateEntity(new UserDTO(id, username, email, fullName, user.getImages(), roleName, enabled), user);
        user.setRole(role(roleName));
        if (password != null && !password.isBlank()) {
            if (password.length()<6) throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự");
            user.setPassword(encoder.encode(password));
        }
        return mapper.toDto(user);
    }
    public void delete(Long id, String actorEmail) {
        User user = user(id);
        if (user.getEmail().equalsIgnoreCase(actorEmail)) throw new IllegalArgumentException("Không thể xóa tài khoản đang đăng nhập");
        if (products.countByOwnerId(id)>0) throw new IllegalArgumentException("Người dùng đang có sản phẩm; hãy chuyển hoặc xóa sản phẩm trước");
        users.delete(user);
    }
    @Transactional(readOnly = true)
    public long productCount(Long id) { return products.countByOwnerId(id); }
    private User user(Long id) { return users.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng")); }
    private vn.iotstar.entity.Role role(String name) {
        if (!"USER".equals(name) && !"ADMIN".equals(name)) throw new IllegalArgumentException("Vai trò không hợp lệ");
        return roles.findByNameIgnoreCase(name).orElseThrow();
    }
    private void validate(String username, String email, String fullName) {
        if (username==null || !username.matches("[A-Za-z0-9_]{3,50}")) throw new IllegalArgumentException("Username phải có 3–50 ký tự chữ, số hoặc _");
        if (email==null || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$") || email.length()>120) throw new IllegalArgumentException("Email không hợp lệ");
        if (fullName==null || fullName.isBlank() || fullName.length()>120) throw new IllegalArgumentException("Họ tên không hợp lệ");
    }
}
