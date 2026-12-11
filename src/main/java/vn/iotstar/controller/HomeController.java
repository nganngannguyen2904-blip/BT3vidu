package vn.iotstar.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import vn.iotstar.service.CategoryService;
import vn.iotstar.service.ProductService;
import vn.iotstar.service.UserService;

@Controller
@RequiredArgsConstructor
public class HomeController {
    private final UserService userService;
    private final CategoryService categoryService;
    private final ProductService productService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("userCount", userService.countUsers());
        model.addAttribute("categoryCount", categoryService.countCategories());
        model.addAttribute("productCount", productService.countProducts());
        model.addAttribute("recentProducts", productService.findRecent(4));
        return "home";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("userCount", userService.countUsers());
        model.addAttribute("categoryCount", categoryService.countCategories());
        model.addAttribute("productCount", productService.countProducts());
        model.addAttribute("recentUsers", userService.findRecent(5));
        model.addAttribute("recentProducts", productService.findRecent(5));
        return "dashboard";
    }
}
