package ua.edu.epam.travelagency.app.user.model.dto;

import lombok.Data;
import ua.edu.epam.travelagency.app.user.model.util.UserRole;

import java.util.List;

@Data
public class UserFilterDTO {

    private String firstName;
    private String lastName;
    private String email;
    private List<UserRole> roles;
}
