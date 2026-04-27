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
import ua.edu.epam.travelagency.app.tour.exception.TourDataException;
import ua.edu.epam.travelagency.app.tour.model.dto.TourDto;
import ua.edu.epam.travelagency.app.tour.model.dto.TourViewDto;
import ua.edu.epam.travelagency.app.tour.service.*;

import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/admin/tours")
public class TourController {

    private final TourService tourService;
    private final CategoryService categoryService;
    private final CountryService countryService;
    private final CityService cityService;
    private final TourAdditionService additionService;

    private void addCommonAttributes(Model model) {
        model.addAttribute("categories", categoryService.getCategoriesDtos());
        model.addAttribute("countries", countryService.getCountriesDtos());
        model.addAttribute("cities", cityService.getCitiesDtos());
        model.addAttribute("additions", additionService.getAdditionDtos());
    }

    /// GET TOURS LIST FOR ADMIN VIEW
    @GetMapping("/list")
    public String tourList(Model model) {
        log.debug("Admin requested full tour list for management");
        List<TourViewDto> viewDtos = tourService.getAllViewsDto();
        addCommonAttributes(model);
        model.addAttribute("tours", viewDtos);
        return "admin/tour/list";
    }

    /// GET FORM TO CREATE TOUR
    @GetMapping("/new")
    public String createTourForm(Model model) {
        log.debug("Displaying tour creation form");

        model.addAttribute("newTour", new TourDto());
        addCommonAttributes(model);

        return "admin/tour/form";
    }

    /// CREATE NEW TOUR
    @PostMapping("/new")
    public String createTour(
            @Valid @ModelAttribute("newTour") TourDto tourDto,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            log.warn("Validation failed for new tour creation: {}", bindingResult.getAllErrors());
            addCommonAttributes(model);
            return "admin/tour/form";
        }
        try {
            log.info("Attempting to create a new tour: '{}'", tourDto.getTitle());
            Long createdTourId = tourService.createNewTour(tourDto);
            log.info("Tour '{}' successfully created with ID: {}", tourDto.getTitle(), createdTourId);
            return "redirect:/tours/" + createdTourId;
        } catch (TourDataException ex) {
            log.error("Business logic error during tour creation: {}", ex.getMessage());
            model.addAttribute(ex.getErrorType().getType(), ex.getMessage());
            addCommonAttributes(model);
            return "admin/tour/form";
        }
    }

    /// GET EDIT FORM FOR TOUR
    @GetMapping("/edit/{id}")
    public String editTour(
            Model model,
            @PathVariable("id") Long id
    ) {
        log.debug("Fetching edit form for tour ID: {}", id);
        TourDto toEdit = tourService.getDtoByIdOrThrow(id);
        model.addAttribute("tour", toEdit);
        addCommonAttributes(model);
        return "admin/tour/edit";
    }

    /// PROCESS EDIT TOUR
    @PostMapping("/edit/{id}")
    public String editTour(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("tour") TourDto tourDto,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model
    ){
        if (bindingResult.hasErrors()) {
            log.warn("Validation failed while updating tour ID {}: {}", id, bindingResult.getAllErrors());
            addCommonAttributes(model);
            return "admin/tour/edit";
        }
        try {
            log.info("Admin update request for tour ID: {}", id);
            tourService.updateTour(tourDto);
            log.info("Tour ID: {} successfully updated", id);
            redirectAttributes.addFlashAttribute("message", "Tour updated successfully");
            return "redirect:/tours/" + id;
        } catch (TourDataException ex) {
            log.error("Error updating tour ID {}: {}", id, ex.getMessage());
            model.addAttribute(ex.getErrorType().getType(), ex.getMessage());
            addCommonAttributes(model);
            return "admin/tour/edit";
        }
    }

    /// DELETE TOUR
    @PostMapping("/delete/{id}")
    public String deleteTour(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            log.warn("Admin initiated deletion of tour ID: {}", id);
            String title = tourService.deleteTourById(id);
            log.info("Tour '{}' (ID: {}) successfully deleted", title, id);
            redirectAttributes.addFlashAttribute("message", "Tour '" + title + "' has been deleted");
        } catch (Exception ex) {
            log.error("Unexpected error while deleting tour ID {}: {}", id, ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Could not delete tour: " + ex.getMessage());
        }
        return "redirect:/admin/tours/list";
    }

}
