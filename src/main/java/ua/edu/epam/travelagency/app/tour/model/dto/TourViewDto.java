package ua.edu.epam.travelagency.app.tour.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TourViewDto {

    private Long id;

    private String title;
    private String description;
    private BigDecimal pricePerPerson;
    private String imageUrl;

    private String categoryName;
    private String cityName;
    private String countryName;
    private List<String> additionNames;

    private LocalDate startDate;
    private LocalDate endDate;

    public Integer getTourDuration() {
        if (startDate != null && endDate != null) {
            return (int) ChronoUnit.DAYS.between(startDate, endDate);
        }
        return null;
    }

}
