package ua.edu.epam.travelagency.app.user.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRegisterDto {

    @NotBlank(message = " ")
    @Size(min = 3, message = "First name should be at least 3 character")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = " ")
    @Size(min = 5, message = "Password must be at least 5 character")
    private String password;

    @NotBlank(message = "Confirm password is required")
    private String confirmPassword;

}
