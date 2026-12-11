package vn.iotstar.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.iotstar.dto.CategoryDTO;
import vn.iotstar.service.CategoryService;

@Controller
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "8") int size,
                       Model model) {
        model.addAttribute("categories", categoryService.findAll(keyword, page, size));
        model.addAttribute("keyword", keyword);
        model.addAttribute("size", size);
        return "categories/list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("categoryDTO", new CategoryDTO());
        model.addAttribute("mode", "create");
        return "categories/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute CategoryDTO categoryDTO,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("mode", "create");
            return "categories/form";
        }
        try {
            categoryService.create(categoryDTO);
            redirect.addFlashAttribute("success", "Thêm danh mục thành công.");
            return "redirect:/categories";
        } catch (IllegalArgumentException e) {
            result.reject("category.error", e.getMessage());
            model.addAttribute("mode", "create");
            return "categories/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("categoryDTO", categoryService.findById(id));
        model.addAttribute("mode", "edit");
        return "categories/form";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable Long id,
                       @Valid @ModelAttribute CategoryDTO categoryDTO,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("mode", "edit");
            return "categories/form";
        }
        try {
            categoryService.update(id, categoryDTO);
            redirect.addFlashAttribute("success", "Cập nhật danh mục thành công.");
            return "redirect:/categories";
        } catch (IllegalArgumentException e) {
            result.reject("category.error", e.getMessage());
            model.addAttribute("mode", "edit");
            return "categories/form";
        }
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            categoryService.delete(id);
            redirect.addFlashAttribute("success", "Xóa danh mục thành công.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/categories";
    }
}
