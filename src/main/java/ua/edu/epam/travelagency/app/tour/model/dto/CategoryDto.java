package ua.edu.epam.travelagency.app.tour.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryDto {

    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 4, max = 30,message = "Name must be between 3 and 30")
    private String name;


}
