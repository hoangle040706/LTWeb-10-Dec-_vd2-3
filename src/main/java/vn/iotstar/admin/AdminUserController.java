package vn.iotstar.admin;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.iotstar.mapper.UserMapper;
import vn.iotstar.repository.UserRepository;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {
    private final AdminUserService service;
    private final UserRepository users;
    private final UserMapper mapper;
    public AdminUserController(AdminUserService service, UserRepository users, UserMapper mapper) {
        this.service=service; this.users=users; this.mapper=mapper;
    }
    @ModelAttribute void account(Authentication auth, Model model) {
        if (auth!=null) users.findByEmailIgnoreCase(auth.getName()).ifPresent(u->model.addAttribute("currentUser",mapper.toDto(u)));
    }
    @GetMapping String list(@RequestParam(defaultValue="") String q, @RequestParam(defaultValue="0") int page, Model model) {
        var result=service.list(q,page);
        model.addAttribute("accounts",result); model.addAttribute("q",q);
        model.addAttribute("productCounts",result.getContent().stream().collect(java.util.stream.Collectors.toMap(vn.iotstar.dto.UserDTO::id,u->service.productCount(u.id()))));
        return "users";
    }
    @GetMapping("/new") String newForm() { return "user-form"; }
    @PostMapping String create(@RequestParam String username, @RequestParam String email, @RequestParam String fullName,
                               @RequestParam String password, @RequestParam String roleName, Model model, RedirectAttributes flash) {
        try { service.create(username,email,fullName,password,roleName); flash.addFlashAttribute("success","Đã thêm người dùng."); return "redirect:/admin/users"; }
        catch (IllegalArgumentException ex) { model.addAttribute("error",ex.getMessage()); return "user-form"; }
    }
    @GetMapping("/{id}/edit") String edit(@PathVariable Long id, Model model) {
        model.addAttribute("account",service.find(id)); return "user-form";
    }
    @PostMapping("/{id}") String update(Authentication auth, @PathVariable Long id, @RequestParam String username, @RequestParam String email, @RequestParam String fullName, @RequestParam String roleName,
                                         @RequestParam(defaultValue="false") boolean enabled, @RequestParam(defaultValue="") String password,
                                         Model model, RedirectAttributes flash) {
        try { service.update(id,auth.getName(),username,email,fullName,roleName,enabled,password); flash.addFlashAttribute("success","Đã cập nhật người dùng."); return "redirect:/admin/users"; }
        catch (IllegalArgumentException ex) { model.addAttribute("error",ex.getMessage()); model.addAttribute("account",service.find(id)); return "user-form"; }
    }
    @PostMapping("/{id}/delete") String delete(Authentication auth, @PathVariable Long id, RedirectAttributes flash) {
        try { service.delete(id,auth.getName()); flash.addFlashAttribute("success","Đã xóa người dùng."); }
        catch (IllegalArgumentException ex) { flash.addFlashAttribute("error",ex.getMessage()); }
        return "redirect:/admin/users";
    }
}
