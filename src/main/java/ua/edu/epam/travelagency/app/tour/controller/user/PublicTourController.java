package ua.edu.epam.travelagency.app.tour.controller.user;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import ua.edu.epam.travelagency.app.tour.model.dto.*;
import ua.edu.epam.travelagency.app.tour.model.dto.filter.TourFilterDto;
import ua.edu.epam.travelagency.app.tour.service.*;

import java.util.List;


@Slf4j
@Controller
@PreAuthorize("permitAll()")
@RequiredArgsConstructor
@RequestMapping("/tours")
public class PublicTourController {

    private final TourService tourService;
    private final CategoryService categoryService;
    private final CountryService countryService;
    private final CityService cityService;
    private final TourAdditionService tourAdditionService;

    private static void addSortToModel(Model model, Page<TourViewDto> page, Sort.Order sortOrder) {
        model.addAttribute("page", page);

        if (sortOrder != null) {
            model.addAttribute("sortField", sortOrder.getProperty());
            model.addAttribute("sortDir", sortOrder.getDirection().name().toLowerCase());
        } else {
            model.addAttribute("sortField", "id");
            model.addAttribute("sortDir", "desc");
        }
    }

    private void addFilterDataToModel(Model model) {
        List<CategoryDto> categories = categoryService.getCategoriesDtos();
        List<CountryDto> countries = countryService.getCountriesDtos();
        List<CityDto> cities = cityService.getCitiesDtos();
        List<TourAdditionDto> additions = tourAdditionService.getAdditionDtos();

        model.addAttribute("categories", categories);
        model.addAttribute("countries", countries);
        model.addAttribute("cities", cities);
        model.addAttribute("additions", additions);

    }

    /// COMMON
    /// GET LIST OF TOURS
    @GetMapping()
    public String getToursListView(
            @PageableDefault(size = 3,sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
            @Valid @ModelAttribute(name = "filters") TourFilterDto filters,
            BindingResult bindingResult,
            Model model
    ) {

        if (bindingResult.hasErrors()) {
            log.warn("Invalid tour filters submitted: {}", bindingResult.getAllErrors());
            addFilterDataToModel(model);
            model.addAttribute("filters", filters);
            return "common/tour/list";
        }

        log.debug("User searching tours with filters: {} and pageable: {}", filters, pageable);

        Page<TourViewDto> page = tourService.getPagedTours(filters, pageable);

        log.info("Found {} tours for current search criteria", page.getTotalElements());

        Sort.Order sortOrder = pageable.getSort().stream().findFirst().orElse(null);
        addSortToModel(model, page, sortOrder);
        addFilterDataToModel(model);

        model.addAttribute("tours", page.getContent());
        model.addAttribute("filters", filters);

        return "common/tour/list";
    }

    /// GET LIST OF PACKAGE TOUR
    @GetMapping("/package")
    public String getPackageToursListView(
            @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
            Model model
    ) {
        log.debug("Request for package tours list, page: {}", pageable.getPageNumber());

        Page<TourViewDto> page = tourService.getPagedPackageTours(pageable);
        Sort.Order sortOrder = pageable.getSort().stream().findFirst().orElse(null);

        addSortToModel(model, page, sortOrder);
        model.addAttribute("tours", page.getContent());

        return "common/tour/packages-tour";
    }


    /// GET TOUR DETAILS BY ID
    @GetMapping("/{id}")
    public String getTourDetailsView(@PathVariable("id") Long id, Model model) {
        log.debug("Accessing tour details ID: {}", id);

        TourViewDto tour = tourService.getViewById(id);
        model.addAttribute("tour", tour);

        return "common/tour/details";
    }
}
