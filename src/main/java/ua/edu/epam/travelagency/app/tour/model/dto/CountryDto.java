package ua.edu.epam.travelagency.app.tour.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CountryDto {

    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 20,message = "Name length must be between 3 and 20 characters")
    private String name;

    List<CityDto> cities = new ArrayList<>();

}
