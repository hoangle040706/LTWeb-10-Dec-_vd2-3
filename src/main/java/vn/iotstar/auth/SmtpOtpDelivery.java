package vn.iotstar.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@Profile("full")
public class SmtpOtpDelivery implements OtpDelivery {
    private final JavaMailSender sender;
    private final String from;
    public SmtpOtpDelivery(JavaMailSender sender, @Value("${app.mail.from}") String from) { this.sender=sender; this.from=from; }
    @Override public void send(String email, String code, String type) {
        SimpleMailMessage message=new SimpleMailMessage();
        message.setFrom(from); message.setTo(email); message.setSubject("IOTSTAR SHOP - mã xác thực");
        message.setText("Mã xác thực của bạn: " + code + "\nMã có hiệu lực trong 5 phút. Không chia sẻ mã này.");
        sender.send(message);
    }
}
