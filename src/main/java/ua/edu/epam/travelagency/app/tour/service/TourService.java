package ua.edu.epam.travelagency.app.tour.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import ua.edu.epam.travelagency.app.tour.model.dto.TourDto;
import ua.edu.epam.travelagency.app.tour.model.dto.TourViewDto;
import ua.edu.epam.travelagency.app.tour.model.dto.filter.TourFilterDto;
import ua.edu.epam.travelagency.app.tour.model.entity.Tour;
import ua.edu.epam.travelagency.app.tour.model.mapper.TourMapper;
import ua.edu.epam.travelagency.app.tour.repository.TourRepository;
import ua.edu.epam.travelagency.app.tour.service.util.FilterValidator;
import ua.edu.epam.travelagency.app.tour.service.util.TourBuilder;
import ua.edu.epam.travelagency.app.tour.service.util.TourSpecification;
import ua.edu.epam.travelagency.app.tour.service.util.TourValidator;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TourService {

    private final TourRepository tourRepository;
    private final TourMapper tourMapper;
    private final TourValidator tourValidator;
    private final TourBuilder tourBuilder;
    private final FilterValidator filterValidator;


    /// GET DTO BY ID
    public TourDto getDtoByIdOrThrow(Long id) {
        Tour entity = tourRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Tour not found"));
        return tourMapper.toDto(entity);
    }

    /// GET TOUR VIEW BY ID
    public TourViewDto getViewById(Long id) {
        Tour tour = tourRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Tour not found"));

        return tourMapper.toViewDto(tour);
    }

    /// GET ALL VIEWS
    public List<TourViewDto> getAllViewsDto() {
        List<Tour> list = tourRepository.findAll();
        return list.stream().map(tourMapper::toViewDto).toList();
    }

    /// CREATE NEW TOUR
    public Long createNewTour(TourDto dto) {
        log.info("Starting creation of a new tour: '{}'", dto.getTitle());

        tourValidator.validateTour(dto, dto.getId());
        Tour created = tourBuilder.buildTour(dto, new Tour());
        Tour saved = tourRepository.save(created);

        log.info("Tour successfully created. Assigned ID: {}", saved.getId());
        return saved.getId();
    }

    /// UPDATE TOUR
    public void updateTour(TourDto dto) {
        log.info("Updating tour ID: {} ('{}')", dto.getId(), dto.getTitle());

        Tour toUpdated = tourRepository.findById(dto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Tour not found"));

        tourValidator.validateTour(dto, dto.getId());
        tourBuilder.buildTour(dto, toUpdated);
        tourRepository.save(toUpdated);

        log.info("Tour ID: {} successfully updated", dto.getId());
    }

    /// DELETE BY ID
    public String deleteTourById(Long id) {
        log.warn("Deleting tour ID: {}", id);
        Tour entity = tourRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Tour not found"));

        String title = entity.getTitle();
        tourRepository.delete(entity);

        log.info("Tour '{}' (ID: {}) deleted successfully", title, id);
        return title;
    }

    /// GET PAGED TOURS
    public Page<TourViewDto> getPagedTours(TourFilterDto filters, Pageable pageable) {
        log.debug("Fetching paged tours with filters: {}", filters);
        filterValidator.validateFilters(filters);

        Specification<Tour> tourSpecification = new TourSpecification(filters);
        Page<Tour> tourPage = tourRepository.findAll(tourSpecification, pageable);

        log.info("Fetched {} tours for page {}", tourPage.getNumberOfElements(), pageable.getPageNumber());
        return tourPage.map(tourMapper::toViewDto);
    }

    /// GET PAGED PACKED TOURS
    public Page<TourViewDto> getPagedPackageTours(Pageable pageable) {
        Page<Tour> packageTours = tourRepository.findToursWithAdditions(pageable);

        return packageTours.map(tourMapper::toViewDto);
    }
}
