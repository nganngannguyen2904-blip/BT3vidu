package vn.iotstar.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.iotstar.dto.ProductDTO;
import vn.iotstar.security.CustomUserDetails;
import vn.iotstar.service.CategoryService;
import vn.iotstar.service.ProductService;

@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "8") int size,
                       Model model) {
        model.addAttribute("products", productService.findAll(keyword, categoryId, page, size));
        model.addAttribute("categories", categoryService.findAllList());
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("size", size);
        return "products/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        return "products/detail";
    }

    @GetMapping("/create")
    public String create(Model model) {
        ProductDTO dto = new ProductDTO();
        dto.setStock(10);
        model.addAttribute("productDTO", dto);
        model.addAttribute("categories", categoryService.findAllList());
        model.addAttribute("mode", "create");
        return "products/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute ProductDTO productDTO,
                         BindingResult result,
                         @RequestParam(required = false) MultipartFile imageFile,
                         Authentication authentication,
                         Model model,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAllList());
            model.addAttribute("mode", "create");
            return "products/form";
        }
        try {
            CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
            productService.create(productDTO, imageFile, principal.getId());
            redirect.addFlashAttribute("success", "Thêm sản phẩm thành công.");
            return "redirect:/products";
        } catch (IllegalArgumentException e) {
            result.reject("product.error", e.getMessage());
            model.addAttribute("categories", categoryService.findAllList());
            model.addAttribute("mode", "create");
            return "products/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("productDTO", productService.findById(id));
        model.addAttribute("categories", categoryService.findAllList());
        model.addAttribute("mode", "edit");
        return "products/form";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable Long id,
                       @Valid @ModelAttribute ProductDTO productDTO,
                       BindingResult result,
                       @RequestParam(required = false) MultipartFile imageFile,
                       Model model,
                       RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAllList());
            model.addAttribute("mode", "edit");
            return "products/form";
        }
        try {
            productService.update(id, productDTO, imageFile);
            redirect.addFlashAttribute("success", "Cập nhật sản phẩm thành công.");
            return "redirect:/products";
        } catch (IllegalArgumentException e) {
            result.reject("product.error", e.getMessage());
            model.addAttribute("categories", categoryService.findAllList());
            model.addAttribute("mode", "edit");
            return "products/form";
        }
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        productService.delete(id);
        redirect.addFlashAttribute("success", "Xóa sản phẩm thành công.");
        return "redirect:/products";
    }
}
