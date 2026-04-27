package ua.edu.epam.travelagency.app.tour.model.mapper;


import org.springframework.stereotype.Component;
import ua.edu.epam.travelagency.app.tour.model.dto.TourAdditionDto;
import ua.edu.epam.travelagency.app.tour.model.entity.TourAddition;

@Component
public class TourAdditionMapper {

    public TourAddition toEntity(TourAdditionDto dto) {
        if(dto == null) return null;
        return TourAddition.builder()
                .id(dto.getId())
                .name(dto.getName())
                .build();
    }

    public TourAdditionDto toDto(TourAddition entity) {
        if(entity == null) return null;
        return TourAdditionDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .build();
    }
}
