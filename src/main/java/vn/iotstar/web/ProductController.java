package vn.iotstar.web;

import java.math.BigDecimal;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.iotstar.product.ProductService;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.mapper.UserMapper;

@Controller
@RequestMapping("/products")
public class ProductController {
    private final ProductService products;
    private final UserRepository users;
    private final UserMapper mapper;
    public ProductController(ProductService products, UserRepository users, UserMapper mapper) {
        this.products = products; this.users = users; this.mapper = mapper;
    }
    @ModelAttribute void account(Authentication auth, Model model) {
        if (auth != null) users.findByEmailIgnoreCase(auth.getName()).ifPresent(u -> model.addAttribute("currentUser", mapper.toDto(u)));
    }
    @GetMapping String list(Authentication auth, @RequestParam(defaultValue = "") String q,
                           @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("products", products.list(auth.getName(), q, page, 8));
        model.addAttribute("q", q);
        return "products";
    }
    @GetMapping("/new") String newForm() { return "product-form"; }
    @PostMapping String create(Authentication auth, @RequestParam String name,
                               @RequestParam(defaultValue = "") String description, @RequestParam BigDecimal price,
                               Model model, RedirectAttributes flash) {
        try { products.create(auth.getName(), name, description, price); flash.addFlashAttribute("success", "Đã thêm sản phẩm."); return "redirect:/products"; }
        catch (IllegalArgumentException ex) { model.addAttribute("error", ex.getMessage()); return "product-form"; }
    }
    @GetMapping("/{id}/edit") String edit(Authentication auth, @PathVariable Long id, Model model) {
        model.addAttribute("product", products.find(auth.getName(), id)); return "product-form";
    }
    @PostMapping("/{id}") String update(Authentication auth, @PathVariable Long id, @RequestParam String name,
                                         @RequestParam(defaultValue = "") String description, @RequestParam BigDecimal price,
                                         Model model, RedirectAttributes flash) {
        try { products.update(auth.getName(), id, name, description, price); flash.addFlashAttribute("success", "Đã cập nhật sản phẩm."); return "redirect:/products"; }
        catch (IllegalArgumentException ex) { model.addAttribute("error", ex.getMessage()); model.addAttribute("product", products.find(auth.getName(), id)); return "product-form"; }
    }
    @PostMapping("/{id}/delete") String delete(Authentication auth, @PathVariable Long id, RedirectAttributes flash) {
        products.delete(auth.getName(), id); flash.addFlashAttribute("success", "Đã xóa sản phẩm."); return "redirect:/products";
    }
}
