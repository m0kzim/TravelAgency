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
import ua.edu.epam.travelagency.app.tour.model.dto.CityDto;
import ua.edu.epam.travelagency.app.tour.model.dto.CountryDto;
import ua.edu.epam.travelagency.app.tour.service.CityService;
import ua.edu.epam.travelagency.app.tour.service.CountryService;

import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/admin")
public class LocationController {

    private final CountryService countryService;
    private final CityService cityService;

    /// DISPLAY LIST OF COUNTRIES & CITIES
    @GetMapping("/location/list")
    public String getLocations(Model model) {
        log.debug("Admin requested location list");
        List<CountryDto> countries = countryService.getCountriesDtos();
        List<CityDto> cities = cityService.getCitiesDtos();
        model.addAttribute("countries", countries);
        model.addAttribute("cities", cities);
        return "admin/location/list";
    }

/// COUNTRIES
    /// DISPLAY CREATING NEW COUNTRY
    @GetMapping("/location/new/country")
    public String getCountryCreateForm(Model model) {
        model.addAttribute("newCountry", new CountryDto());
        return "admin/location/country-form";
    }

    /// PROCESSING CREATE NEW COUNTRY
    @PostMapping("/location/new/country")
    public String addNewCountry(
            @Valid @ModelAttribute("newCountry") CountryDto countryDto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            log.warn("Validation errors while creating country: {}", bindingResult.getAllErrors());
            return "admin/location/country-form";
        }

        try {
            CountryDto saved = countryService.createNewCountry(countryDto);
            log.info("Admin created new country: {}", saved.getName());
            redirectAttributes.addFlashAttribute("message", "Country " + saved.getName() + " created");
            return "redirect:/admin/location/list";
        } catch (NameConflictException ex) {
            log.warn("Country creation conflict: {}", ex.getMessage());
            model.addAttribute("nameError", ex.getMessage());
            return "admin/location/country-form";
        }
    }

    /// RENAME COUNTRY FORM
    @GetMapping("/location/rename/country/{id}")
    public String renameCountry(
            @PathVariable(name = "id") Long id,
            Model model
    ){
        CountryDto toRename = countryService.getDtoByIdOrThrow(id);
        model.addAttribute("country", toRename);

        return "admin/location/country-rename";
    }

    /// PROCESSING RENAME COUNTRY
    @PostMapping("/location/rename/country/{id}")
    public String renameCountry(
            @PathVariable Long id,
            @Valid @ModelAttribute("country") CountryDto countryDto,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "admin/location/country-rename";
        }
        try {
            countryService.renameCountry(countryDto);
            log.info("Admin renamed country ID: {} to '{}'", id, countryDto.getName());
            redirectAttributes.addFlashAttribute("message", "Country with id : " + id + " has been renamed");
        } catch (NameConflictException ex) {
            log.warn("Conflict while renaming country ID {}: {}", id, ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/location/list";
    }

    /// DELETE COUNTRY
    @PostMapping("/location/delete/country/{id}")
    public String deleteCountry(@PathVariable Long id, RedirectAttributes redirectAttributes){
        try {
            log.info("Admin initiated deletion of country ID: {}", id);
            countryService.deleteById(id);
            redirectAttributes.addFlashAttribute("message", "Country deleted successfully");
        } catch (EntityDeleteConflictException ex) {
            log.error("Conflict deleting country ID {}: {}", id, ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/location/list";
    }

/// CITIES
    /// DISPLAY CITY CREATE FORM
    @GetMapping("/location/new/city/{countryId}")
    public String getCityCreateForm(
            @PathVariable("countryId") Long countryId,
            Model model
    ) {
        CityDto cityWhichAdd = new  CityDto();
        cityWhichAdd.setCountryId(countryId);

        model.addAttribute("newCity", cityWhichAdd);
        model.addAttribute("country", countryService.getDtoByIdOrThrow(countryId));
        return "admin/location/city-form";
    }

    /// ADDING CITY TO THE COUNTRY
    @PostMapping("/location/new/city/{countryId}")
    public String addCityToCountry(
            @PathVariable("countryId") Long countryId,
            @Valid @ModelAttribute(name="newCity") CityDto cityToAdd,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model
    ){
        CountryDto countryDto = countryService.getDtoByIdOrThrow(countryId);
        if (bindingResult.hasErrors()) {
            log.warn("Validation failed for adding city to country {}: {}", countryDto.getName(), bindingResult.getAllErrors());
            model.addAttribute("country", countryDto);
            return "admin/location/city-form";
        }
        try {
            CityDto added = cityService.addNewCityToCountry(cityToAdd, countryDto);
            log.info("Admin added city '{}' to country '{}'", added.getName(), countryDto.getName());
            redirectAttributes.addFlashAttribute("message", "City " + added.getName() + " added to " + countryDto.getName());
            return "redirect:/admin/location/list";
        } catch (NameConflictException ex) {
            log.warn("City name conflict in country {}: {}", countryDto.getName(), ex.getMessage());
            model.addAttribute("nameError", ex.getMessage());
            model.addAttribute("country", countryDto);
            return "admin/location/city-form";
        }
    }

/// EDIT LOCATION
    /// DISPlAY LOCATION TO EDIT
    @GetMapping("/location/edit/{countryId}")
    public String editLocation(
            @PathVariable("countryId") Long id,
            Model model
    ){
        CountryDto countryDto = countryService.getDtoByIdOrThrow(id);
        model.addAttribute("country",countryDto);
        return "admin/location/edit";
    }

    /// RENAME CITY
    /// GET FORM TO RENAME CITY
    @GetMapping("/location/rename/city/{cityId}")
    public String renameCity(
            @PathVariable("cityId") Long id,
            Model model
    ){
        CityDto cityDto = cityService.getDtoByIdOrThrow(id);
        model.addAttribute("city",cityDto);
        return "admin/location/city-rename";
    }

    /// SAVE RENAMED CITY
    @PostMapping("/location/rename/city/{cityId}")
    public String renameCity(
            @PathVariable Long cityId,
            @Valid @ModelAttribute("city") CityDto cityDto,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model
    ){
        if (bindingResult.hasErrors()) return "admin/location/city-rename";

        try {
            cityService.renameCity(cityId, cityDto.getName());
            log.info("Admin successfully renamed city ID: {} to '{}'", cityId, cityDto.getName());
            redirectAttributes.addFlashAttribute("message", "City renamed successfully");
            return "redirect:/admin/location/list";
        } catch (NameConflictException ex) {
            log.warn("Conflict while renaming city ID {}: {}", cityId, ex.getMessage());
            model.addAttribute("nameError", ex.getMessage());
            return "admin/location/city-rename";
        }
    }

    /// DELETE CITY FROM COUNTRY
    @PostMapping("/location/delete/city/{cityId}")
    public String deleteCity(@PathVariable("cityId") Long id, RedirectAttributes redirectAttributes){
        CityDto dto = cityService.getDtoByIdOrThrow(id);
        try {
            log.info("Admin initiated deletion of city ID: {} ('{}')", id, dto.getName());
            cityService.deleteCity(id);
            redirectAttributes.addFlashAttribute("message", "City deleted successfully");
        } catch (EntityDeleteConflictException ex) {
            log.error("Conflict deleting city ID {}: {}", id, ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/location/edit/" + dto.getCountryId();
    }


}
