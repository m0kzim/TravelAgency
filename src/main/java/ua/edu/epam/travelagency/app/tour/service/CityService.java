package ua.edu.epam.travelagency.app.tour.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ua.edu.epam.travelagency.app.tour.exception.EntityDeleteConflictException;
import ua.edu.epam.travelagency.app.tour.exception.type.DeleteConflictType;
import ua.edu.epam.travelagency.app.tour.exception.type.NameConflictType;
import ua.edu.epam.travelagency.app.tour.model.dto.CityDto;
import ua.edu.epam.travelagency.app.tour.model.dto.CountryDto;
import ua.edu.epam.travelagency.app.tour.model.entity.City;
import ua.edu.epam.travelagency.app.tour.model.entity.Country;
import ua.edu.epam.travelagency.app.tour.model.mapper.CityMapper;
import ua.edu.epam.travelagency.app.tour.repository.CityRepository;
import ua.edu.epam.travelagency.app.tour.repository.CountryRepository;
import ua.edu.epam.travelagency.app.tour.repository.TourRepository;
import ua.edu.epam.travelagency.app.tour.service.util.NameFormatter;
import ua.edu.epam.travelagency.app.tour.service.util.NameValidation;

import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CityService {

    private final CityRepository cityRepository;
    private final CountryRepository countryRepository;
    private final CityMapper cityMapper;
    private final TourRepository tourRepository;
    private final NameValidation nameValidation;
    private final NameFormatter nameFormatter;

    /// GET ALL EXISTING CITIES
    public List<CityDto> getCitiesDtos() {
        return cityRepository.findAll()
                .stream().map(cityMapper::toDto).toList();
    }

    /// GET CITY BY ID OR THROW
    public CityDto getDtoByIdOrThrow(Long id) {
        City city = cityRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("City not found"));
        return cityMapper.toDto(city);
    }

    /// ADD NEW CITY TO COUNTRY
    public CityDto addNewCityToCountry(CityDto cityDto, CountryDto countryDto) {
        log.info("Adding city '{}' to country ID: {}", cityDto.getName(), countryDto.getId());

        Country country = countryRepository.findById(countryDto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Country not found"));

        String formattedName = nameFormatter.formatLocation(cityDto.getName());
        boolean isExist = cityRepository.existsByNameAndCountry(formattedName, country);

        nameValidation.validateUniqueNameOnCreate(NameConflictType.CITY_CREATE, formattedName, country.getId(), isExist);

        City city = City.builder().name(formattedName).country(country).build();
        City saved = cityRepository.save(city);
        log.info("City '{}' saved with ID: {}", saved.getName(), saved.getId());
        return cityMapper.toDto(saved);
    }

    /// RENAME CITY BY ID
    public void renameCity(Long cityId, String newName) {
        log.warn("Attempting to rename city ID: {}", cityId);
        City city = cityRepository.findById(cityId).orElseThrow(
                () -> new EntityNotFoundException("City not found")
        );
        String formattedName = nameFormatter.formatLocation(newName);

        Long existingCityId = cityRepository.findIdByNameAndCountry(formattedName,city.getCountry());

        nameValidation.validateUniqueNameOnUpdate(
                NameConflictType.CITY_UPDATE,
                formattedName,
                cityId,
                existingCityId
        );

        city.setName(formattedName);
        cityRepository.save(city);
        log.info("City ID: {} successfully renamed to {}", cityId, formattedName);
    }

    /// DELETE CITY BY ID
    public void deleteCity(Long id) {
        log.warn("Attempting to delete city ID: {}", id);
        City city = cityRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("City not found"));

        if (tourRepository.existsByCity_Id(id)) {
            log.error("Deletion failed: City ID {} is used in tours", id);
            throw new EntityDeleteConflictException(DeleteConflictType.DELETE_LOCATION_CITY, city.getCountry().getId());
        }
        cityRepository.delete(city);
        log.info("City ID: {} successfully deleted", id);
    }
}
