package vn.iotstar.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.security.CustomUserDetails;
import vn.iotstar.service.UserService;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;

    @GetMapping
    public String profile(Authentication authentication, Model model) {
        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        model.addAttribute("user", userService.findById(principal.getId()));
        return "profile/index";
    }

    @PostMapping("/update")
    public String update(@RequestParam String fullName,
                         @RequestParam String email,
                         Authentication authentication,
                         RedirectAttributes redirect) {
        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        UserDTO current = userService.findById(principal.getId());
        current.setFullName(fullName.trim());
        current.setEmail(email.trim());
        try {
            userService.update(principal.getId(), current);
            redirect.addFlashAttribute("success", "Cập nhật hồ sơ thành công.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }
}
