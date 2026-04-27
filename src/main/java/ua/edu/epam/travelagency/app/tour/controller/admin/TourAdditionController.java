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
import ua.edu.epam.travelagency.app.tour.model.dto.TourAdditionDto;
import ua.edu.epam.travelagency.app.tour.service.TourAdditionService;

@Slf4j
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/admin")
public class TourAdditionController {

    private final TourAdditionService tourAdditionService;

    /// GET ALL ADDITIONS
    @GetMapping("/addition/list")
    public String getTourAdditions(Model model) {
        log.debug("Admin requested tour additions list");
        model.addAttribute("additions", tourAdditionService.getAdditionDtos());
        return "admin/addition/list";
    }

    /// DISPLAY NEW ADDITION FORM
    @GetMapping("/addition/new")
    public String createNewAddition(Model model) {
        model.addAttribute("newAddition", new TourAdditionDto());
        return "admin/addition/form";
    }

    /// POST NEW ADDITION
    @PostMapping("/addition/new")
    public String createNewAddition(
            @Valid @ModelAttribute("newAddition") TourAdditionDto dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            log.warn("Validation failed for new tour addition: {}", bindingResult.getAllErrors());
            return "admin/addition/form";
        }

        try {
            tourAdditionService.createNewAddition(dto);
            log.info("Admin successfully created new tour addition: '{}'", dto.getName());
            redirectAttributes.addFlashAttribute("message", "Addition created successfully");
            return "redirect:/admin/addition/list";
        } catch (NameConflictException ex) {
            log.warn("Conflict while creating tour addition: {}", ex.getMessage());
            model.addAttribute("nameError", ex.getMessage());
            return "admin/addition/form";
        }
    }

    /// DISPLAY RENAME FORM
    @GetMapping("/addition/rename/{id}")
    public String renameAddition(
            @PathVariable("id") Long id,
            Model model
    ) {
        log.debug("Fetching rename form for addition ID: {}", id);
        TourAdditionDto additionDto = tourAdditionService.getDtoByIdOrThrow(id);
        model.addAttribute("addition", additionDto);
        return "admin/addition/rename";
    }

    /// POST RENAME FORM
    @PostMapping("/addition/rename/{id}")
    public String renameAddition(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("addition") TourAdditionDto dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            log.warn("Validation failed for renaming addition ID {}: {}", id, bindingResult.getAllErrors());
            return "admin/addition/rename";
        }

        try {
            tourAdditionService.renameAddition(dto);
            log.info("Admin successfully renamed addition ID {} to '{}'", id, dto.getName());
            redirectAttributes.addFlashAttribute("message", "Addition renamed successfully");
            return "redirect:/admin/addition/list";
        } catch (NameConflictException ex) {
            log.warn("Name conflict while renaming addition ID {}: {}", id, ex.getMessage());
            model.addAttribute("nameError", ex.getMessage());
            return "admin/addition/rename";
        }
    }

    /// DELETE ADDITION
    @PostMapping("/addition/delete/{id}")
    public String deleteAddition(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            log.info("Admin initiated deletion of addition ID: {}", id);
            TourAdditionDto toDelete = tourAdditionService.getDtoByIdOrThrow(id);
            tourAdditionService.deleteAddition(toDelete);
            log.info("Successfully deleted addition ID: {}", id);
            redirectAttributes.addFlashAttribute("message", "Addition deleted successfully");
        } catch (EntityDeleteConflictException ex) {
            log.error("Conflict while deleting addition ID {}: {}", id, ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        } catch (Exception ex) {
            log.error("Unexpected error during deletion of addition ID {}: {}", id, ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "An unexpected error occurred");
        }
        return "redirect:/admin/addition/list";
    }

}
