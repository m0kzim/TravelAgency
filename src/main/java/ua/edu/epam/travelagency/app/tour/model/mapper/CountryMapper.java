package ua.edu.epam.travelagency.app.tour.model.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ua.edu.epam.travelagency.app.tour.model.dto.CityDto;
import ua.edu.epam.travelagency.app.tour.model.dto.CountryDto;
import ua.edu.epam.travelagency.app.tour.model.entity.Country;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CountryMapper {

    private final CityMapper cityMapper;

    public Country toEntity(CountryDto dto){
        if (dto == null) return null;
        return Country.builder()
                .id(dto.getId())
                .name(dto.getName())
                .build();
    }

    public CountryDto toDto(Country entity){
        if (entity == null) return null;
        List<CityDto> cities = entity.getCities() != null
                ? entity.getCities().stream()
                .map(cityMapper::toDto)
                .toList()
                : new ArrayList<>();
        return CountryDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .cities(cities)
                .build();
    }
}
