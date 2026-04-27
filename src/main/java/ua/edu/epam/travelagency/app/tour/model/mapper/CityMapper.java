package ua.edu.epam.travelagency.app.tour.model.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ua.edu.epam.travelagency.app.tour.model.dto.CityDto;
import ua.edu.epam.travelagency.app.tour.model.entity.City;
import ua.edu.epam.travelagency.app.tour.model.entity.Country;
import ua.edu.epam.travelagency.app.tour.repository.CountryRepository;

@Component
@RequiredArgsConstructor
public class CityMapper {

    private final CountryRepository countryRepository;

    public City toEntity(CityDto dto) {
        if (dto == null) {return null;}
        Country country = new Country();
        if (dto.getCountryId() != null) {
            country = countryRepository.getReferenceById(dto.getCountryId());
        }
        return City.builder()
                .id(dto.getId())
                .name(dto.getName())
                .country(country)
                .build();
    }

    public CityDto toDto(City entity) {
        if (entity == null) {return null;}
        return CityDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .countryId(entity.getCountry()!= null ? entity.getCountry().getId() : null)
                .build();
    }
}
