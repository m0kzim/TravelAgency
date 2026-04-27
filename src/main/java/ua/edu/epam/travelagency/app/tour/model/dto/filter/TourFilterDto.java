package ua.edu.epam.travelagency.app.tour.model.dto.filter;


import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TourFilterDto {
    private Long countryId;
    private Long cityId;

    @DecimalMin(value = "100.0", message = "Minimum price must be at least 100")
    @DecimalMax(value = "100000.0", message = "Maximum price cannot exceed 100 000")
    private BigDecimal minPrice;

    @DecimalMin(value = "100.0", message = "Minimum price must be at least 100")
    @DecimalMax(value = "100000.0", message = "Maximum price cannot exceed 100 000")
    private BigDecimal maxPrice;

    @FutureOrPresent(message = "Start date must be today or a future date")
    private LocalDate startDate;

    @Future(message = "End date must be in the future")
    private LocalDate endDate;

    private List<Long> categoryIds;

    private List<Long> additionIds;

}