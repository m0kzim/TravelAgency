package ua.edu.epam.travelagency.app.tour.model.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ua.edu.epam.travelagency.app.tour.model.entity.Tour;
import ua.edu.epam.travelagency.app.tour.model.dto.TourDto;
import ua.edu.epam.travelagency.app.tour.model.dto.TourViewDto;
import ua.edu.epam.travelagency.app.tour.model.entity.TourAddition;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TourMapper {
    public TourDto toDto(Tour entity) {
        if (entity == null) {
            return null;
        }
        TourDto dto = TourDto.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .pricePerPerson(entity.getPricePerPerson())
                .imageUrl(entity.getImageUrl())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())

                .categoryId(entity.getCategory().getId())
                .cityId(entity.getCity().getId())
                .countryId(entity.getCity().getCountry().getId())
                .build();
        if (entity.getTourAdditions() != null) {
            List<Long> ids = entity.getTourAdditions()
                    .stream()
                    .map(TourAddition::getId)
                    .toList();
            dto.setAdditionIds(ids);
        }
        return dto;
    }

    public TourViewDto toViewDto(Tour entity) {
        if (entity == null) return null;

        return TourViewDto.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .pricePerPerson(entity.getPricePerPerson())
                .imageUrl(entity.getImageUrl())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .categoryName(entity.getCategory() != null ? entity.getCategory().getName() : "N/A")
                .cityName(entity.getCity() != null ? entity.getCity().getName() : "N/A")
                .countryName(entity.getCity() != null && entity.getCity().getCountry() != null
                        ? entity.getCity().getCountry().getName()
                        : "N/A")
                .additionNames(entity.getTourAdditions() != null
                        ? entity.getTourAdditions().stream().map(TourAddition::getName).toList()
                        : List.of())
                .build();
    }


}
