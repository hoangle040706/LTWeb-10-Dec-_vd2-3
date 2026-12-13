package vn.iotstar.auth;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.entity.OtpToken;
import vn.iotstar.repository.OtpTokenRepository;

@Service
public class OtpService {
    private final OtpTokenRepository tokens;
    private final PasswordEncoder encoder;
    private final OtpDelivery delivery;
    private final SecureRandom random = new SecureRandom();

    public OtpService(OtpTokenRepository tokens, PasswordEncoder encoder, OtpDelivery delivery) {
        this.tokens = tokens; this.encoder = encoder; this.delivery = delivery;
    }

    @Transactional
    public void send(String email, String type) {
        String normalized = email.trim().toLowerCase();
        if (!type.equals("REGISTER") && !type.equals("RESET_PASSWORD")) throw new IllegalArgumentException("Loại OTP không hợp lệ");
        if (tokens.findTopByEmailIgnoreCaseAndTypeOrderByIdDesc(normalized, type)
            .filter(token -> token.getCreatedAt().isAfter(LocalDateTime.now().minusSeconds(60))).isPresent()) return;
        tokens.deleteByEmailIgnoreCaseAndType(normalized, type);
        String code = "%06d".formatted(random.nextInt(1_000_000));
        tokens.save(new OtpToken(normalized, type, encoder.encode(code)));
        delivery.send(normalized, code, type);
    }

    @Transactional
    public boolean verify(String email, String code, String type) {
        var found = tokens.findTopByEmailIgnoreCaseAndTypeAndUsedFalseOrderByIdDesc(email.trim(), type);
        if (found.isEmpty()) return false;
        OtpToken token = found.get();
        if (!token.getExpiresAt().isAfter(LocalDateTime.now()) || token.getAttempts() >= 5) return false;
        if (!encoder.matches(code, token.getOtpHash())) {
            token.recordFailure();
            return false;
        }
        token.markUsed();
        return true;
    }
}
