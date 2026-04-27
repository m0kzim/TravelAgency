package ua.edu.epam.travelagency.app.user.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import ua.edu.epam.travelagency.app.user.model.util.AuthProvider;
import ua.edu.epam.travelagency.app.user.model.util.UserRole;

import java.time.LocalDate;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDto {

    private Long id;

    @NotBlank(message = "First name is required")
    @Size(min = 3, message = "First name should be at least 3 character")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    private UserRole role;

    private AuthProvider authProvider;

    private LocalDate createdAt;

    @Override
    public String toString() {
        return String.format(
                "id=%d, name:%s, surname:%s, email:%s, role:%s, provider:%s, createdAt:%s",
                id, firstName, lastName, email, role, authProvider,createdAt);
    }
}
