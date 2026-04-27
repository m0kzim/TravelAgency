package ua.edu.epam.travelagency.app.tour.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CityDto {

    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 1, max = 30, message = "Name length must be between 1 and 30 characters")
    private String name;

    private Long countryId;
}
