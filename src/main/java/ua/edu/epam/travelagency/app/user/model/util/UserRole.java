package ua.edu.epam.travelagency.app.user.model.util;

import lombok.Getter;

@Getter
public enum UserRole {
    ADMIN("ROLE_ADMIN"),
    USER("ROLE_USER");


    private final String role;

    UserRole(String role) {
        this.role = role;
    }
}
