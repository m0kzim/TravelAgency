package ua.edu.epam.travelagency.app.user.model.util;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import ua.edu.epam.travelagency.app.user.model.User;
import ua.edu.epam.travelagency.app.user.repository.UserRepository;
import ua.edu.epam.travelagency.app.user.service.oauth2.CustomSecurityUser;

@Component
@RequiredArgsConstructor
public class CustomUserResolver {

    private final UserRepository userRepository;

    public User resolveUser(Object principal) {
        if (principal instanceof CustomSecurityUser customUser) {
            return customUser.user(); // OAuth2 user
        } else if (principal instanceof User user) {
            return user; // already our entity
        } else if (principal instanceof UserDetails userDetails) {
            return userRepository.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new EntityNotFoundException("User not found"));
        } else {
            throw new RuntimeException("Cannot resolve user from principal"); //make smth wrong
        }
    }
}
