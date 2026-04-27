package ua.edu.epam.travelagency.app.reservation.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ua.edu.epam.travelagency.app.reservation.model.util.ReservationStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationDto {

    private Long id;

    private Long tourId;

    private Long userId;

    private String userEmail;

    private String tourTitle;

    private LocalDate tourStartDate;

    private LocalDate tourEndDate;

    private ReservationStatus status;

    private LocalDateTime updatedAt;

    private LocalDateTime createdAt;
}
