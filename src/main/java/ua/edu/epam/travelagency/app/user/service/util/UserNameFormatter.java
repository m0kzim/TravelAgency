package ua.edu.epam.travelagency.app.user.service.util;

import org.springframework.stereotype.Component;

@Component
public class UserNameFormatter {

    public String format(String name) {
        if (name == null || name.trim().isBlank()) {
            return name;
        }

        String trimmedName = name.trim();
        return Character.toUpperCase(trimmedName.charAt(0)) +
                trimmedName.substring(1).toLowerCase();
    }
}
