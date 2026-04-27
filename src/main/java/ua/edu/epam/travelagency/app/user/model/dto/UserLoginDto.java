package ua.edu.epam.travelagency.app.user.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginDto {

    @NotEmpty
    @Email
    private String email;

    @NotEmpty
    @Size(min = 5, message = "Password must be at least 5 character")
    private String password;
}
