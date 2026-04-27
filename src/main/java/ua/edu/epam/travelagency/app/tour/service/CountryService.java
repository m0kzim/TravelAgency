package ua.edu.epam.travelagency.app.tour.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ua.edu.epam.travelagency.app.tour.exception.EntityDeleteConflictException;
import ua.edu.epam.travelagency.app.tour.exception.type.DeleteConflictType;
import ua.edu.epam.travelagency.app.tour.exception.type.NameConflictType;
import ua.edu.epam.travelagency.app.tour.model.dto.CountryDto;
import ua.edu.epam.travelagency.app.tour.model.entity.City;
import ua.edu.epam.travelagency.app.tour.model.entity.Country;
import ua.edu.epam.travelagency.app.tour.model.mapper.CountryMapper;
import ua.edu.epam.travelagency.app.tour.repository.CountryRepository;
import ua.edu.epam.travelagency.app.tour.repository.TourRepository;
import ua.edu.epam.travelagency.app.tour.service.util.NameFormatter;
import ua.edu.epam.travelagency.app.tour.service.util.NameValidation;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class CountryService {

    private final CountryRepository countryRepository;
    private final CountryMapper countryMapper;
    private final TourRepository tourRepository;
    private final NameValidation nameValidation;
    private final NameFormatter nameFormatter;

    /// GET COUNTRY OR THROW
    public CountryDto getDtoByIdOrThrow(Long id) {
       log.debug("Processing to find country with id : {}", id);
        Country searchedCountry = countryRepository.findById(id).orElseThrow(
                ()->new EntityNotFoundException("Country with id : " + id + " not found")
        );
        log.debug("Found country with id : {}", id);
        return countryMapper.toDto(searchedCountry);
    }

    /// GET ALL EXISTING COUNTRIES
    public List<CountryDto> getCountriesDtos() {
        return countryRepository.findAll()
                .stream().map(countryMapper::toDto).toList();
    }

    /// CREATE NEW COUNTRY
    public CountryDto createNewCountry(CountryDto countryDto) {
        String formattedName = nameFormatter.formatLocation(countryDto.getName());
        log.info("Creating new country: '{}'", formattedName);

        boolean isExist = countryRepository.existsByName(formattedName);
        nameValidation.validateUniqueNameOnCreate(NameConflictType.COUNTRY_CREATE, formattedName, countryDto.getId(), isExist);

        Country toSave = Country.builder().name(formattedName).cities(new ArrayList<>()).build();
        Country saved = countryRepository.save(toSave);

        log.info("Country '{}' created with ID: {}", saved.getName(), saved.getId());
        return countryMapper.toDto(saved);
    }

    /// RENAME COUNTRY
    public void renameCountry(CountryDto dto) {
        String formattedName = nameFormatter.formatLocation(dto.getName());
        log.info("Request to rename country ID: {} to '{}'", dto.getId(), formattedName);

        Long existingCountryId = countryRepository.findIdByName(formattedName);

        nameValidation.validateUniqueNameOnUpdate(
                NameConflictType.COUNTRY_UPDATE,
                formattedName,
                dto.getId(),
                existingCountryId
        );

        Country country = countryRepository.findById(dto.getId())
                .orElseThrow(() -> {
                    log.error("Rename failed: Country with ID {} not found", dto.getId());
                    return new EntityNotFoundException("Country with id " + dto.getId() + " not found");
                });

        String oldName = country.getName();
        country.setName(formattedName);
        countryRepository.save(country);

        log.info("Country ID: {} successfully renamed from '{}' to '{}'", dto.getId(), oldName, formattedName);
    }

    /// DELETE COUNTRY BY ID
    public void deleteById(Long id) {
        log.warn("Request to delete country ID: {}", id);
        Country country = countryRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Country not found"));

        for (City city : country.getCities()) {
            if (tourRepository.existsByCity_Id(city.getId())) {
                log.error("Cannot delete country ID {}: City '{}' is linked to tours", id, city.getName());
                throw new EntityDeleteConflictException(DeleteConflictType.DELETE_LOCATION_COUNTRY, id);
            }
        }
        countryRepository.deleteById(id);
        log.info("Country ID: {} and its cities deleted successfully", id);
    }


}
