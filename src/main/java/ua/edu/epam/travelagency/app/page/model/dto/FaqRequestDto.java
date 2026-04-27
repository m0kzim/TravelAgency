package ua.edu.epam.travelagency.app.page.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ua.edu.epam.travelagency.app.page.model.util.FaqRequestStatus;
import ua.edu.epam.travelagency.app.user.model.User;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FaqRequestDto {

    private Long id;

    @NotBlank(message = "Email is required")
    @Email(message = "Illegal email format")
    private String email;

    @NotBlank(message = " ")
    @Size(min = 20, max = 250, message = "Question must be between 20 and 250 characters")
    private String question;

    @Size(min = 10, max = 255,message = " ")
    private String answer;

    private User answeredBy;

    private FaqRequestStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
