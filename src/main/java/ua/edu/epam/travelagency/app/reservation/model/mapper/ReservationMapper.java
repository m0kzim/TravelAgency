package ua.edu.epam.travelagency.app.reservation.model.mapper;

import org.springframework.stereotype.Component;
import ua.edu.epam.travelagency.app.reservation.model.ReservationEntity;
import ua.edu.epam.travelagency.app.reservation.model.dto.ReservationDto;
import ua.edu.epam.travelagency.app.reservation.model.util.ReservationStatus;

@Component
public class ReservationMapper {

    public ReservationDto toDto(ReservationEntity entity){
        return ReservationDto.builder()
                .id(entity.getId())
                .tourId(entity.getTour().getId())
                .userId(entity.getUser().getId())
                .userEmail(entity.getUser().getEmail())
                .tourTitle(entity.getTour().getTitle())
                .tourStartDate(entity.getTour().getStartDate())
                .tourEndDate(entity.getTour().getEndDate())
                .status(entity.getStatus() == null ? ReservationStatus.PENDING : entity.getStatus())
                .updatedAt(entity.getUpdatedAt())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
