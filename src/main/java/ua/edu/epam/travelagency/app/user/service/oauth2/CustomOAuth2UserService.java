package ua.edu.epam.travelagency.app.user.service.oauth2;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import ua.edu.epam.travelagency.app.user.model.User;
import ua.edu.epam.travelagency.app.user.model.util.AuthProvider;
import ua.edu.epam.travelagency.app.user.model.util.UserRole;
import ua.edu.epam.travelagency.app.user.repository.UserRepository;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private static final String TEMP_PASSWORD = "$NO_OWN_PASSWORD$";
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private User processOAuth2User(OAuth2GoogleUser googleUser) {
        String email = googleUser.getEmail();
        return userRepository.findByEmail(email)
                .map(u -> {
                    log.debug("Found existing user with email: {}. Updating provider info.", email);
                    return updateExistingUser(u, googleUser);
                })
                .orElseGet(() -> {
                    log.info("No existing user found with email: {}. Proceeding with new registration.", email);
                    return registerNewUser(googleUser);
                });
    }
    private User registerNewUser(OAuth2GoogleUser googleUser) {
        User user = User.builder()
                .firstName(googleUser.getFirstName())
                .lastName(googleUser.getLastName())
                .email(googleUser.getEmail())
                .provider(AuthProvider.GOOGLE)
                .providerId(googleUser.getAttributes().get("sub").toString())
                .password(passwordEncoder.encode(TEMP_PASSWORD))
                .role(UserRole.USER)
                .enabled(true)
                .build();
        User savedUser = userRepository.save(user);
        log.info("Successfully registered new Google user: {} (ID: {})", savedUser.getEmail(), savedUser.getId());

        return savedUser;
    }
    private User updateExistingUser(User user, OAuth2GoogleUser googleUser) {
        log.info("Updating existing user (ID: {}) with Google Provider ID", user.getId());
        user.setProvider(AuthProvider.GOOGLE);
        user.setProviderId(googleUser.getAttributes().get("sub").toString());
        return userRepository.save(user);
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        log.debug("OAuth2 login attempt via provider: {}", userRequest.getClientRegistration().getRegistrationId());
        OAuth2User oAuth2User = super.loadUser(userRequest);

        Map<String,Object> attributes = oAuth2User.getAttributes();
        OAuth2GoogleUser googleUser = new OAuth2GoogleUser(attributes);
        log.info("Processing OAuth2 user login for email: {}", googleUser.getEmail());

        User user = processOAuth2User(googleUser);
        return new CustomSecurityUser(user,attributes);
    }


}
