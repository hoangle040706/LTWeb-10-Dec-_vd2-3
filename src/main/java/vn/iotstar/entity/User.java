package vn.iotstar.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 50)
    private String username;
    @Column(nullable = false, unique = true, length = 120)
    private String email;
    @Column(length = 500)
    private String images;
    @Column(nullable = false, length = 150)
    private String password;
    @Nationalized
    @Column(nullable = false, length = 120)
    private String fullName;
    @Column(nullable = false)
    private boolean enabled = true;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    protected User() {}
    public User(String email, String password, String fullName, Role role) {
        this(email.substring(0, email.indexOf('@')), email, password, fullName, role);
    }
    public User(String username, String email, String password, String fullName, Role role) {
        this.username = username; this.email = email; this.password = password; this.fullName = fullName; this.role = role;
    }
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getUsername() { return username; }
    public String getImages() { return images; }
    public void setImages(String images) { this.images = images; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public boolean isEnabled() { return enabled; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Role getRole() { return role; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void setPassword(String password) { this.password = password; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setRole(Role role) { this.role = role; }
}
