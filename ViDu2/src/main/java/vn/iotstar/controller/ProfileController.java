package vn.iotstar.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.iotstar.dto.ChangePasswordDTO;
import vn.iotstar.dto.ProfileDTO;
import vn.iotstar.security.CustomUserDetails;
import vn.iotstar.security.CustomUserDetailsService;
import vn.iotstar.service.FileStorageService;
import vn.iotstar.service.ProductService;
import vn.iotstar.service.UserService;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;
    private final ProductService productService;
    private final FileStorageService fileStorageService;
    private final CustomUserDetailsService userDetailsService;

    @GetMapping
    public String profile(Authentication authentication, Model model) {
        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        model.addAttribute("profileDTO", userService.getProfile(principal.getId()));
        model.addAttribute("changePasswordDTO", new ChangePasswordDTO());
        model.addAttribute("myProductCount", productService.countByUser(principal.getId()));
        return "profile/index";
    }

    @PostMapping("/update")
    public String update(@Valid @ModelAttribute ProfileDTO profileDTO,
                         BindingResult result,
                         @RequestParam(required = false) MultipartFile avatar,
                         Authentication authentication,
                         Model model,
                         RedirectAttributes redirect) {
        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        if (result.hasErrors()) {
            profileDTO.setUsername(principal.getUsername());
            profileDTO.setImages(principal.getImages());
            profileDTO.setRoleName(principal.getRole());
            model.addAttribute("changePasswordDTO", new ChangePasswordDTO());
            model.addAttribute("myProductCount", productService.countByUser(principal.getId()));
            return "profile/index";
        }
        try {
            String avatarPath = fileStorageService.store(avatar, "avatars");
            userService.updateProfile(principal.getId(), profileDTO, avatarPath);

            UserDetails updatedDetails = userDetailsService.loadUserByUsername(principal.getUsername());
            Authentication newAuth = new UsernamePasswordAuthenticationToken(
                    updatedDetails, authentication.getCredentials(), updatedDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(newAuth);

            redirect.addFlashAttribute("success", "Cập nhật hồ sơ thành công!");
            return "redirect:/profile";
        } catch (IllegalArgumentException e) {
            result.reject("profile.error", e.getMessage());
            profileDTO.setUsername(principal.getUsername());
            profileDTO.setImages(principal.getImages());
            profileDTO.setRoleName(principal.getRole());
            model.addAttribute("changePasswordDTO", new ChangePasswordDTO());
            model.addAttribute("myProductCount", productService.countByUser(principal.getId()));
            return "profile/index";
        }
    }

    @PostMapping("/change-password")
    public String changePassword(@Valid @ModelAttribute ChangePasswordDTO changePasswordDTO,
                                 BindingResult result,
                                 Authentication authentication,
                                 Model model,
                                 RedirectAttributes redirect) {
        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        if (result.hasErrors()) {
            model.addAttribute("profileDTO", userService.getProfile(principal.getId()));
            model.addAttribute("myProductCount", productService.countByUser(principal.getId()));
            return "profile/index";
        }
        try {
            userService.changePassword(principal.getId(), changePasswordDTO);
            redirect.addFlashAttribute("success", "Đổi mật khẩu thành công!");
            return "redirect:/profile";
        } catch (IllegalArgumentException e) {
            result.reject("password.error", e.getMessage());
            model.addAttribute("profileDTO", userService.getProfile(principal.getId()));
            model.addAttribute("myProductCount", productService.countByUser(principal.getId()));
            return "profile/index";
        }
    }
}
