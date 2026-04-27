package ua.edu.epam.travelagency.app.page.model.dto;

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
public class FaqAnswerDTO {

   private Long id;

   private String email;

   @NotBlank(message = " ")
   @Size(min = 10, max = 255,message = "Size must be from 10 to 255 character")
   private String answer;

   private String answeredBy;
}
