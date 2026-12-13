package vn.iotstar.web;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.iotstar.auth.AuthService;
import vn.iotstar.auth.OtpService;
import vn.iotstar.repository.UserRepository;

@Controller
public class AuthController {
    private final AuthService auth;
    private final OtpService otp;
    private final UserRepository users;

    public AuthController(AuthService auth, OtpService otp, UserRepository users) {
        this.auth = auth; this.otp = otp; this.users = users;
    }

    @GetMapping("/register") String registerPage() { return "register"; }

    @PostMapping("/register")
    String register(@RequestParam String username, @RequestParam String email,
                    @RequestParam String fullName, @RequestParam String password,
                    Model model, RedirectAttributes flash) {
        try {
            auth.register(username, email, fullName, password);
            flash.addFlashAttribute("success", "OTP đã được tạo. Xem email ở chế độ full hoặc console ở chế độ demo.");
            return "redirect:/verify-otp?email=" + encode(email.trim());
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "register";
        }
    }

    @GetMapping("/verify-otp")
    String verifyPage(@RequestParam(defaultValue = "") String email, Model model) {
        model.addAttribute("email", email);
        return "verify-otp";
    }

    @PostMapping("/verify-otp")
    String verify(@RequestParam String email, @RequestParam String code, Model model, RedirectAttributes flash) {
        if (!auth.verifyRegistration(email, code)) {
            model.addAttribute("email", email);
            model.addAttribute("error", "OTP không hợp lệ hoặc đã hết hạn.");
            return "verify-otp";
        }
        flash.addFlashAttribute("success", "Tài khoản đã được kích hoạt. Hãy đăng nhập.");
        return "redirect:/login";
    }

    @PostMapping("/resend-otp")
    String resend(@RequestParam String email, RedirectAttributes flash) {
        if (users.findByEmailIgnoreCase(email).filter(user -> !user.isEnabled()).isPresent())
            otp.send(email, "REGISTER");
        flash.addFlashAttribute("success", "Nếu tài khoản chờ xác nhận, hãy dùng OTP gần nhất; sau 60 giây có thể yêu cầu mã mới.");
        return "redirect:/verify-otp?email=" + encode(email.trim());
    }

    @GetMapping("/forgot-password") String forgotPage() { return "forgot-password"; }

    @PostMapping("/forgot-password")
    String forgot(@RequestParam String email, RedirectAttributes flash) {
        auth.forgotPassword(email);
        flash.addFlashAttribute("success", "Nếu email tồn tại, OTP đặt lại mật khẩu đã được gửi.");
        return "redirect:/reset-password?email=" + encode(email.trim());
    }

    @GetMapping("/reset-password")
    String resetPage(@RequestParam(defaultValue = "") String email, Model model) {
        model.addAttribute("email", email);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    String reset(@RequestParam String email, @RequestParam String code, @RequestParam String newPassword,
                 Model model, RedirectAttributes flash) {
        try {
            if (auth.resetPassword(email, code, newPassword)) {
                flash.addFlashAttribute("success", "Mật khẩu đã được thay đổi. Hãy đăng nhập.");
                return "redirect:/login";
            }
            model.addAttribute("error", "OTP không hợp lệ hoặc đã hết hạn.");
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
        }
        model.addAttribute("email", email);
        return "reset-password";
    }

    private String encode(String value) { return URLEncoder.encode(value, StandardCharsets.UTF_8); }
}
