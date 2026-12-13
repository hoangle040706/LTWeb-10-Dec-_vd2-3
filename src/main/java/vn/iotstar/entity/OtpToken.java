package vn.iotstar.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "otp_tokens", indexes = @Index(name = "idx_otp_email_type", columnList = "email,type"))
public class OtpToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 150)
    private String email;
    @Column(nullable = false, length = 30)
    private String type;
    @Column(nullable = false, length = 100)
    private String otpHash;
    @Column(nullable = false)
    private LocalDateTime expiresAt;
    @Column(nullable = false)
    private int attempts;
    @Column(nullable = false)
    private boolean used;
    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected OtpToken() {}
    public OtpToken(String email, String type, String otpHash) {
        this.email = email; this.type = type; this.otpHash = otpHash;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = createdAt.plusMinutes(5);
    }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getOtpHash() { return otpHash; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public int getAttempts() { return attempts; }
    public boolean isUsed() { return used; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
    public void recordFailure() { attempts++; }
    public void markUsed() { used = true; }
}
