package ua.edu.epam.travelagency.app.tour.service.util;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ua.edu.epam.travelagency.app.tour.model.dto.TourDto;
import ua.edu.epam.travelagency.app.tour.model.entity.Category;
import ua.edu.epam.travelagency.app.tour.model.entity.City;
import ua.edu.epam.travelagency.app.tour.model.entity.Tour;
import ua.edu.epam.travelagency.app.tour.model.entity.TourAddition;
import ua.edu.epam.travelagency.app.tour.repository.CategoryRepository;
import ua.edu.epam.travelagency.app.tour.repository.CityRepository;
import ua.edu.epam.travelagency.app.tour.repository.TourAdditionRepository;

import java.util.HashSet;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TourBuilder {

    private final CategoryRepository categoryRepository;
    private final CityRepository cityRepository;
    private final TourAdditionRepository additionRepository;

    private void applyRelations(TourDto dto, Tour tour) {

        Category tourCategory = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new EntityNotFoundException("Category not found"));
        tour.setCategory(tourCategory);

        City tourCity = cityRepository.findById(dto.getCityId())
                .orElseThrow(() -> new EntityNotFoundException("City not found"));
        tour.setCity(tourCity);

        if (dto.getAdditionIds() != null && !dto.getAdditionIds().isEmpty()) {
            List<TourAddition> additions = additionRepository.findAllById(dto.getAdditionIds());
            tour.setTourAdditions(new HashSet<>(additions));
        }else{
            tour.setTourAdditions(new HashSet<>());
        }
    }

    public Tour buildTour(TourDto dto, Tour tour) {

        tour.setTitle(dto.getTitle());
        tour.setDescription(dto.getDescription());
        tour.setPricePerPerson(dto.getPricePerPerson());
        tour.setStartDate(dto.getStartDate());
        tour.setEndDate(dto.getEndDate());
        tour.setImageUrl(dto.getImageUrl());
        applyRelations(dto, tour);

        return tour;
    }

}
