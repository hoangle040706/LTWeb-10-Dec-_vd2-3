package vn.iotstar.auth;

import java.util.concurrent.ConcurrentHashMap;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!full")
public class DemoOtpDelivery implements OtpDelivery {
    private final ConcurrentHashMap<String, String> codes = new ConcurrentHashMap<>();

    @Override public void send(String email, String code, String type) {
        codes.put(email.toLowerCase(), code);
        System.out.printf("[DEMO OTP] %s (%s): %s%n", email, type, code);
    }

    public String lastCode(String email) { return codes.get(email.toLowerCase()); }
}
