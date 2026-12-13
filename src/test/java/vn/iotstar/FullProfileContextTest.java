package vn.iotstar;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import vn.iotstar.auth.OtpDelivery;
import vn.iotstar.auth.SmtpOtpDelivery;
import vn.iotstar.image.CloudinaryImageStorage;
import vn.iotstar.image.ImageStorage;
import vn.iotstar.repository.UserRepository;

@SpringBootTest
@ActiveProfiles("full")
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:full-test;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.mail.host=localhost",
    "app.mail.from=test@example.com",
    "app.cloudinary.url=cloudinary://key:secret@testcloud"
})
class FullProfileContextTest {
    @Autowired OtpDelivery delivery;
    @Autowired ImageStorage storage;
    @Autowired UserRepository users;
    @Test void wiresRealAdaptersWithoutDemoAccounts() {
        assertInstanceOf(SmtpOtpDelivery.class, delivery);
        assertInstanceOf(CloudinaryImageStorage.class, storage);
        assertEquals(0, users.count());
    }
}
