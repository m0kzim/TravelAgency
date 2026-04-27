package ua.edu.epam.travelagency.app.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.edu.epam.travelagency.app.tour.exception.TourDataException;
import ua.edu.epam.travelagency.app.tour.model.dto.TourDto;
import ua.edu.epam.travelagency.app.tour.model.entity.*;
import ua.edu.epam.travelagency.app.tour.repository.TourRepository;
import ua.edu.epam.travelagency.app.tour.service.TourService;
import ua.edu.epam.travelagency.app.tour.service.util.TourBuilder;
import ua.edu.epam.travelagency.app.tour.service.util.TourValidator;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TourServiceTest {

    @Mock
    private TourRepository tourRepository;
    @Mock
    private TourValidator tourValidator;
    @Mock
    private TourBuilder tourBuilder;

    @InjectMocks
    private TourService tourService;

    private Tour tour;
    private TourDto dto;

    @BeforeEach
    void setUp() {
        Category category = Category.builder().id(1L).name("Category").build();
        Country country = Country.builder().id(1L).name("Country").build();
        City city = City.builder().id(1L).name("City").country(country).build();
        TourAddition addition = TourAddition.builder().id(1L).name("Addition").build();
        TourAddition addition2 = TourAddition.builder().id(2L).name("Addition2").build();

        tour = Tour.builder()
                .id(1L)
                .title("Test_tour")
                .description("Test_desc")
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(10))
                .category(category)
                .city(city)
                .tourAdditions(Set.of(addition,addition2))
                .build();

        dto = TourDto.builder()
                .title("Tour")
                .build();
    }


    @Test
    void shouldSuccessfullyCreateNewTour_onCreate() {
        when(tourBuilder.buildTour(eq(dto), any(Tour.class))).thenReturn(tour);
        when(tourRepository.save(tour)).thenReturn(tour);

        Long resultId = tourService.createNewTour(dto);

        assertEquals(tour.getId(), resultId);
        verify(tourValidator).validateTour(dto, dto.getId());
        verify(tourBuilder).buildTour(eq(dto), any(Tour.class));
        verify(tourRepository).save(tour);
    }


    @Test
    void shouldThrowTourDataException_onCreate(){

        doThrow(TourDataException.class).when(tourValidator).validateTour(dto,dto.getId());

        assertThrows(TourDataException.class, ()->tourService.createNewTour(dto));

        verify(tourBuilder,never()).buildTour(dto,new Tour());
        verify(tourRepository,never()).save(tour);
    }

    /// UPDATE TOUR
    @Test
    void shouldUpdateExistingTour_onUpdate(){
        dto.setId(1L);

        when(tourRepository.findById(dto.getId())).thenReturn(Optional.of(tour));

        tourService.updateTour(dto);

        verify(tourValidator).validateTour(dto,dto.getId());
        verify(tourBuilder).buildTour(dto,tour);
        verify(tourRepository).save(tour);

    }

    @Test
    void shouldThrowEntityNotFoundException_onUpdate(){
        when(tourRepository.findById(dto.getId())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, ()->tourService.updateTour(dto));

        verify(tourValidator, never()).validateTour(any(), any());
        verify(tourBuilder, never()).buildTour(any(), any());
        verify(tourRepository, never()).save(any());

    }

    /// DELETE
    @Test
    void shouldDeleteExistingTour_onDelete(){
        when(tourRepository.findById(1L)).thenReturn(Optional.of(tour));

        String result = tourService.deleteTourById(1L);


        assertEquals(tour.getTitle(), result);
        verify(tourRepository).delete(any(Tour.class));
    }

    @Test
    void shouldThrowEntityNotFoundException_onDelete(){
        when(tourRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, ()->tourService.deleteTourById(1L));

        verify(tourRepository, never()).delete(any(Tour.class));
    }
}