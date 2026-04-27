package ua.edu.epam.travelagency.app.tour.service.util;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

@Component
public class NameFormatter {

    public String formatName(String name) {
        if (name == null || name.isBlank()) {
            return "";
        }
        String cleanName = name.trim().toLowerCase();

        return cleanName.substring(0, 1).toUpperCase() + cleanName.substring(1);
    }

    public String formatLocation(String name) {
        if (name == null || name.isEmpty()) {
            return "";
        }

        String spaced = name.replaceAll("-", " ");

        String[] parts = spaced.split("\\s+");

        return Arrays.stream(parts)
                .filter(p -> !p.isBlank())
                .map(p -> p.substring(0,1).toUpperCase() + p.substring(1).toLowerCase())
                .collect(Collectors.joining(" "));

    }
}
