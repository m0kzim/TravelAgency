package ua.edu.epam.travelagency.app.tour.model.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TourDto {

    private Long id;

    @NotEmpty(message = "Tour title should not be empty")
    @Size(min = 6,max=25,message = "Tour title must be between 6 and 25 character")
    private String title;

    @NotEmpty(message = "Tour description should not be empty")
    @Size(min = 20,max=2000,message = "Tour description must be between 20 and 2000 character")
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "100.0",message = "Tour price should be greater than 100")
    @DecimalMax(value = "100000.0",message = "Tour price should be less than 100 000")
    private BigDecimal pricePerPerson;

    private String imageUrl;

    @FutureOrPresent(message = "Start day should be today or in the future")
    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @Future(message = "End day should be in the future")
    @NotNull(message = "End date is required")
    private LocalDate endDate;


    @NotNull(message = "Category is required")
    private Long categoryId;

    @NotNull(message = "Location is required")
    private Long cityId;

    private Long countryId;
    public List<Long> additionIds = new ArrayList<>();

    public Integer getTourDuration() {
        if (startDate != null && endDate != null) {
            return (int) ChronoUnit.DAYS.between(startDate, endDate);
        }
        return null;
    }

}
