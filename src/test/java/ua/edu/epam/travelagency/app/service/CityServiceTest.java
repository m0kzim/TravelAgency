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
import ua.edu.epam.travelagency.app.tour.model.dto.CityDto;
import ua.edu.epam.travelagency.app.tour.model.dto.CountryDto;
import ua.edu.epam.travelagency.app.tour.model.entity.City;
import ua.edu.epam.travelagency.app.tour.model.entity.Country;
import ua.edu.epam.travelagency.app.tour.model.mapper.CityMapper;
import ua.edu.epam.travelagency.app.tour.repository.CityRepository;
import ua.edu.epam.travelagency.app.tour.repository.CountryRepository;
import ua.edu.epam.travelagency.app.tour.repository.TourRepository;
import ua.edu.epam.travelagency.app.tour.service.CityService;
import ua.edu.epam.travelagency.app.tour.service.util.NameFormatter;
import ua.edu.epam.travelagency.app.tour.service.util.NameValidation;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CityServiceTest {

    @Mock
    private CityRepository cityRepository;

    @Mock
    private CountryRepository countryRepository;

    @Mock
    private CityMapper cityMapper;

    @Mock
    private TourRepository tourRepository;

    @Mock
    private NameValidation nameValidation;

    @Mock
    private NameFormatter nameFormatter;

    @InjectMocks
    private CityService cityService;

    private CountryDto countryDto;
    private CityDto cityDto;
    private Country country;
    private City city;
    private final String invalidName = "  tesT ";
    private final String formattedName = "Test";

    @BeforeEach
    void setUp() {
        countryDto = CountryDto.builder().id(1L).name("TestCountry").cities(new ArrayList<>()).build();
        cityDto = CityDto.builder().name(invalidName).build();

        country = Country.builder().id(1L).name("TestCountry").cities(new ArrayList<>()).build();
        city = City.builder().name(formattedName).country(country).build();

    }

    /// CREATE
    @Test
    void shouldAddNewCityToExistingCountrySuccessfully_onCreate() {
        when(countryRepository.findById(country.getId())).thenReturn(Optional.of(country));
        when(cityRepository.existsByNameAndCountry(formattedName, country)).thenReturn(Boolean.FALSE);
        when(nameFormatter.formatLocation(cityDto.getName())).thenReturn(formattedName);
        when(cityRepository.save(city)).thenReturn(city);

        cityService.addNewCityToCountry(cityDto,countryDto);

        verify(cityRepository).save(any(City.class));
        verify(cityMapper).toDto(any(City.class));

    }

    @Test
    void shouldThrowEntityNotFoundException_whenCountryDoesNotExists_onCreate() {
        when(countryRepository.findById(country.getId())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> cityService.addNewCityToCountry(cityDto,countryDto));

        verify(cityRepository,never()).save(any(City.class));

    }

    @Test
    void shouldThrowNameConflictException_whenCityAlreadyInCountry_onCreate() {
        when(countryRepository.findById(country.getId())).thenReturn(Optional.of(country));
        when(nameFormatter.formatLocation(cityDto.getName())).thenReturn(formattedName);
        when(cityRepository.existsByNameAndCountry(formattedName, country)).thenReturn(Boolean.TRUE);
        doThrow(new NameConflictException(NameConflictType.CITY_CREATE, formattedName, null))
                .when(nameValidation)
                .validateUniqueNameOnCreate(eq(NameConflictType.CITY_CREATE), eq(formattedName), any(), eq(true));

        assertThrows(NameConflictException.class,()-> cityService.addNewCityToCountry(cityDto,countryDto));

        verify(cityRepository,never()).save(any(City.class));
        verify(cityMapper,never()).toDto(any(City.class));
    }

    /// RENAME
    @Test
    void shouldRenameExistingCitySuccessfully_onUpdate() {
        city.setName("UpdateCase");
        when(cityRepository.findById(city.getId())).thenReturn(Optional.of(city));
        when(nameFormatter.formatLocation(invalidName)).thenReturn(formattedName);
        when(cityRepository.findIdByNameAndCountry(eq(formattedName), any(Country.class))).thenReturn(null);

        cityService.renameCity(city.getId(),invalidName);

        assertEquals(city.getName(),formattedName);
        verify(cityRepository).save(any(City.class));
    }

    @Test
    void shouldThrowEntityNotFoundException_whenCityDoesNotExists_onUpdate() {
        when(cityRepository.findById(city.getId())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> cityService.renameCity(city.getId(),invalidName));

        verify(nameValidation,never()).validateUniqueNameOnCreate(any(),any(),any(),eq(true));
        verify(cityRepository,never()).save(any(City.class));
    }

    @Test
    void shouldThrowNameConflictException_whenCityAlreadyInCountry_onUpdate() {
        when(cityRepository.findById(city.getId())).thenReturn(Optional.of(city));
        when(nameFormatter.formatLocation(anyString())).thenReturn(formattedName);
        when(cityRepository.findIdByNameAndCountry(formattedName, country)).thenReturn(1L);

        doThrow(new NameConflictException(NameConflictType.CITY_UPDATE, formattedName, null))
                .when(nameValidation).validateUniqueNameOnUpdate(NameConflictType.CITY_UPDATE,formattedName,city.getId(),1L);

        assertThrows(NameConflictException.class,()-> cityService.renameCity(city.getId(),invalidName));

        verify(cityRepository,never()).save(any(City.class));
    }

    /// DELETE
    @Test
    void shouldDeleteCitySuccessfully_onDelete() {
        city.setId(1L);
        when(cityRepository.findById(city.getId())).thenReturn(Optional.of(city));
        when(tourRepository.existsByCity_Id(city.getId())).thenReturn(Boolean.FALSE);

        cityService.deleteCity(city.getId());

        verify(cityRepository).delete(any(City.class));
    }

    @Test
    void shouldThrowEntityNotFoundException_whenCityDoesNotExists_onDelete() {
        when(cityRepository.findById(city.getId())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> cityService.deleteCity(city.getId()));

        verify(cityRepository,never()).delete(any(City.class));
    }

    @Test
    void shouldThrowEntityDeleteConflictException_whenCityAlreadyInExistingTour_onDelete() {
        when(cityRepository.findById(city.getId())).thenReturn(Optional.of(city));
        when(tourRepository.existsByCity_Id(city.getId())).thenReturn(Boolean.TRUE);

        assertThrows(EntityDeleteConflictException.class,()-> cityService.deleteCity(city.getId()));

        verify(cityRepository,never()).save(any(City.class));
    }
}