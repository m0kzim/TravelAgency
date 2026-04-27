package ua.edu.epam.travelagency.app.tour.controller.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.edu.epam.travelagency.app.tour.exception.EntityDeleteConflictException;
import ua.edu.epam.travelagency.app.tour.exception.NameConflictException;
import ua.edu.epam.travelagency.app.tour.model.dto.CategoryDto;
import ua.edu.epam.travelagency.app.tour.service.CategoryService;

@Slf4j
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/admin")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping("/category/list")
    public String getCategories(Model model) {
        log.debug("Admin requested category list");
        model.addAttribute("categories", categoryService.getCategoriesDtos());
        return "admin/category/list";
    }

    @GetMapping("/new/category")
    public String getCategoryCreateForm(Model model) {
        model.addAttribute("newCategory", new CategoryDto());
        return "admin/category/form";
    }

    @PostMapping("/new/category")
    public String postNewCategory(
            @Valid @ModelAttribute("newCategory") CategoryDto categoryDto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ){
        if (bindingResult.hasErrors()) {
            log.warn("Validation failed for creating category: {}", bindingResult.getAllErrors());
            return "admin/category/form";
        }
        try {
            categoryService.createNewCategory(categoryDto);
            log.info("Admin successfully created category: {}", categoryDto.getName());
            redirectAttributes.addFlashAttribute("message", "Category created successfully");
            return "redirect:/admin/category/list";
        } catch (NameConflictException ex) {
            log.warn("Name conflict while creating category: {}", ex.getMessage());
            model.addAttribute("nameError", ex.getMessage());
            return "admin/category/form";
        }
    }

    @GetMapping("/category/edit/{id}")
    public String getCategoryEditForm(@PathVariable("id") Long id, Model model){
        CategoryDto dto = categoryService.getDtoByIdOrThrow(id);
        model.addAttribute("category", dto);
        return "admin/category/rename";
    }

    @PostMapping("/category/edit/{id}")
    public String postCategoryEditForm(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("category") CategoryDto dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ){
        if (bindingResult.hasErrors()) {
            log.warn("Validation failed for updating category ID {}: {}", id, bindingResult.getAllErrors());
            return "admin/category/rename";
        }
        try {
            categoryService.renameCategory(dto);
            log.info("Admin successfully updated category ID: {}", id);
            redirectAttributes.addFlashAttribute("message", "Category updated successfully");
            return "redirect:/admin/category/list";
        } catch (NameConflictException ex) {
            log.warn("Name conflict while updating category ID {}: {}", id, ex.getMessage());
            model.addAttribute("nameError", ex.getMessage());
            return "admin/category/rename";
        }
    }

    @PostMapping("/category/delete/{id}")
    public String deleteCategoryById(@PathVariable("id") Long id, RedirectAttributes redirectAttributes){
        try {
            log.info("Admin initiated deletion of category ID: {}", id);
            categoryService.deleteCategoryById(id);
            redirectAttributes.addFlashAttribute("message", "Category deleted successfully");
        } catch (EntityDeleteConflictException ex) {
            log.error("Conflict while deleting category ID {}: {}", id, ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        } catch (Exception ex) {
            log.error("Unexpected error deleting category ID {}: {}", id, ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "An unexpected error occurred");
        }
        return "redirect:/admin/category/list";
    }
}