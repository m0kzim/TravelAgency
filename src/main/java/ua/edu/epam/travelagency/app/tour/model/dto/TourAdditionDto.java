package ua.edu.epam.travelagency.app.tour.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TourAdditionDto {

    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min=4, max=20,message = "Addition names length must be between 4 and 20 character")
    private String name;

}
