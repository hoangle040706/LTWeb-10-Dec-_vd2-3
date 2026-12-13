package vn.iotstar;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.auth.OtpService;
import vn.iotstar.auth.DemoOtpDelivery;

@SpringBootTest
@Transactional
class OtpServiceTest {
    @Autowired OtpService otp;
    @Autowired DemoOtpDelivery delivery;

    @Test void otpWorksOnlyOnce() {
        otp.send("student@example.com", "REGISTER");
        String code = delivery.lastCode("student@example.com");
        assertNotNull(code);
        assertEquals(6, code.length());
        assertFalse(otp.verify("student@example.com", "000000", "REGISTER"));
        assertTrue(otp.verify("student@example.com", code, "REGISTER"));
        assertFalse(otp.verify("student@example.com", code, "REGISTER"));
    }
}
