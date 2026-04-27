package ua.edu.epam.travelagency.app.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.edu.epam.travelagency.app.tour.exception.EntityDeleteConflictException;
import ua.edu.epam.travelagency.app.tour.exception.NameConflictException;
import ua.edu.epam.travelagency.app.tour.exception.type.NameConflictType;
import ua.edu.epam.travelagency.app.tour.model.dto.CountryDto;
import ua.edu.epam.travelagency.app.tour.model.entity.City;
import ua.edu.epam.travelagency.app.tour.model.entity.Country;
import ua.edu.epam.travelagency.app.tour.model.mapper.CountryMapper;
import ua.edu.epam.travelagency.app.tour.repository.CountryRepository;
import ua.edu.epam.travelagency.app.tour.repository.TourRepository;
import ua.edu.epam.travelagency.app.tour.service.CountryService;
import ua.edu.epam.travelagency.app.tour.service.util.NameFormatter;
import ua.edu.epam.travelagency.app.tour.service.util.NameValidation;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CountryServiceTest {

    private CountryDto dto;
    private Country country;
    private final String invalidName = " teST  ";
    private String formattedName = "Test";

    @Mock
    private CountryRepository countryRepository;

    @Mock
    private CountryMapper countryMapper;

    @Mock
    private TourRepository tourRepository;

    @Mock
    private NameValidation nameValidation;

    @Mock
    private NameFormatter nameFormatter;

    @InjectMocks
    private CountryService countryService;

    @BeforeEach
    void setUp() {
        dto = CountryDto.builder().name(invalidName).cities(new ArrayList<>()).build();
        country = Country.builder().id(1L).name(formattedName).cities(new ArrayList<>()).build();
    }


    /// CREATE
    @Test
    void shouldCreateSuccessfullyNewCountry_onCreate() {
        when(nameFormatter.formatLocation(dto.getName())).thenReturn(formattedName);
        when(countryRepository.existsByName(formattedName)).thenReturn(false);
        doNothing().when(nameValidation).validateUniqueNameOnCreate(NameConflictType.COUNTRY_CREATE,formattedName,dto.getId(),false);
        when(countryRepository.save(any())).thenReturn(country);

        countryService.createNewCountry(dto);

        verify(countryRepository).save(any());

    }

    @Test
    void shouldThrowNameConflictException_onCreate() {
        when(nameFormatter.formatLocation(dto.getName())).thenReturn(formattedName);
        when(countryRepository.existsByName(formattedName)).thenReturn(true);
        doThrow(new NameConflictException(
                NameConflictType.COUNTRY_CREATE,
                "Country already exists",
                dto.getId()
        )).when(nameValidation).validateUniqueNameOnCreate(
                eq(NameConflictType.COUNTRY_CREATE),
                eq(formattedName),
                eq(dto.getId()),
                eq(true)
        );

        assertThrows(NameConflictException.class, () -> countryService.createNewCountry(dto));
        verify(countryRepository,never()).save(any());
        verify(countryMapper,never()).toDto(any());
    }

    /// RENAME
    @Test
    void shouldRenameSuccessfullyNewCountry_onUpdate() {
        dto.setId(country.getId());
        formattedName="New Name";

        when(nameFormatter.formatLocation(dto.getName())).thenReturn(formattedName);
        when(countryRepository.findIdByName(formattedName)).thenReturn(null);
        doNothing().when(nameValidation).validateUniqueNameOnUpdate(any(),any(),any(),any());
        when(countryRepository.findById(dto.getId())).thenReturn(Optional.of(country));

        countryService.renameCountry(dto);

        assertEquals(formattedName, country.getName());
        verify(countryRepository).save(any());

    }

    @Test
    void shouldThrowNameConflictException_onUpdate() {
        dto.setId(country.getId());

        when(nameFormatter.formatLocation(dto.getName())).thenReturn(formattedName);
        when(countryRepository.findIdByName(formattedName)).thenReturn(country.getId());

        doThrow(new NameConflictException(
                NameConflictType.COUNTRY_UPDATE,
                "Country already exists",
                dto.getId()
        )).when(nameValidation).validateUniqueNameOnUpdate(
                NameConflictType.COUNTRY_UPDATE,
                formattedName,
                dto.getId(),
                country.getId()
        );

        assertThrows(NameConflictException.class, () -> countryService.renameCountry(dto));

        verify(countryRepository,never()).save(any());
        verify(countryMapper,never()).toDto(any());

    }

    @Test
    void shouldThrowEntityNotFoundException_whenCountryDoesNotExists_onUpdate() {
        dto.setId(country.getId());
        when(nameFormatter.formatLocation(dto.getName())).thenReturn(formattedName);
        when(countryRepository.findIdByName(formattedName)).thenReturn(country.getId());

        when(countryRepository.findById(dto.getId())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> countryService.renameCountry(dto));

        verify(countryRepository,never()).save(any());

    }

    /// DELETE
    @Test
    void shouldDeleteSuccessfullyExistingCountry_onDelete() {
        City city = City.builder().id(10L).name("Kyiv").build();
        country.setCities(List.of(city));

        when(countryRepository.findById(country.getId()))
                .thenReturn(Optional.of(country));
        when(tourRepository.existsByCity_Id(city.getId()))
                .thenReturn(false);

        countryService.deleteById(country.getId());

        verify(countryRepository).deleteById(country.getId());
    }

    @Test
    void shouldThrowEntityNotFoundException_onDelete() {
        when(countryRepository.findById(country.getId()))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> countryService.deleteById(country.getId()));

        verify(countryRepository, never()).deleteById(any());
    }

    @Test
    void shouldThrowEntityDeleteConflictException_WhenCityExistsInTour_onDelete() {
        City city = City.builder().id(1L).name("Kyiv").build();
        country.setCities(List.of(city));

        when(countryRepository.findById(country.getId()))
                .thenReturn(Optional.of(country));
        when(tourRepository.existsByCity_Id(city.getId()))
                .thenReturn(true);

        assertThrows(EntityDeleteConflictException.class,
                () -> countryService.deleteById(country.getId()));

        verify(countryRepository, never()).deleteById(any());
    }

}