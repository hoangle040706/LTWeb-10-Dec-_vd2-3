package vn.iotstar.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import vn.iotstar.mapper.UserMapper;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.product.ProductRepository;

@Controller
public class PageController {
    private final UserRepository users;
    private final UserMapper mapper;
    private final ProductRepository products;

    public PageController(UserRepository users, UserMapper mapper, ProductRepository products) { this.users = users; this.mapper = mapper; this.products = products; }

    @GetMapping("/")
    String home(Authentication authentication, Model model) {
        if (authentication != null) users.findByEmailIgnoreCase(authentication.getName())
            .ifPresent(user -> model.addAttribute("currentUser", mapper.toDto(user)));
        return "home";
    }

    @GetMapping("/login")
    String login() { return "login"; }

    @GetMapping("/dashboard")
    String dashboard(Authentication authentication, Model model) {
        users.findByEmailIgnoreCase(authentication.getName())
            .ifPresent(user -> model.addAttribute("currentUser", mapper.toDto(user)));
        model.addAttribute("userCount", users.count());
        model.addAttribute("productCount", products.count());
        return "dashboard";
    }
}
