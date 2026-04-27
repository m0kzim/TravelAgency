package ua.edu.epam.travelagency.app.user.service.util;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ua.edu.epam.travelagency.app.user.exception.UserInvalidDataException;
import ua.edu.epam.travelagency.app.user.exception.type.UserErrorType;
import ua.edu.epam.travelagency.app.user.model.User;
import ua.edu.epam.travelagency.app.user.model.dto.ChangePasswordDto;
import ua.edu.epam.travelagency.app.user.model.dto.SetPasswordDto;
import ua.edu.epam.travelagency.app.user.model.dto.UserProfileDto;
import ua.edu.epam.travelagency.app.user.model.dto.UserRegisterDto;
import ua.edu.epam.travelagency.app.user.repository.UserRepository;

@Service
public class UserDataValidation {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserDataValidation.class);
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserDataValidation(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    /// REGISTER VALIDATION
    public void validateRegister(UserRegisterDto newUser) {
        if (userRepository.existsByEmail(newUser.getEmail())) {
            LOGGER.warn("User with email {} already exists", newUser.getEmail());
            throw new UserInvalidDataException(
                    UserErrorType.REGISTER_EMAIL_ALREADY_TAKEN, newUser
            );
        }
        if (!newUser.getPassword().equals(newUser.getConfirmPassword())) {
            LOGGER.warn("Passwords do not match");
            throw new UserInvalidDataException(
                    UserErrorType.REGISTER_PASSWORD_DONT_MATCH, newUser
            );
        }
        LOGGER.debug("User with email {} successfully registered", newUser.getEmail());
    }

    /// EDIT VALIDATE
    public void validateEdit(UserProfileDto editUser) {
        User existing = userRepository.findById(editUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        String newEmail = editUser.getEmail();
        if (newEmail != null && !newEmail.isBlank() && !newEmail.equals(existing.getEmail())) {
            if (userRepository.existsByEmail(newEmail)) {
                throw new UserInvalidDataException(
                        UserErrorType.EDIT_EMAIL_ALREADY_TAKEN, editUser
                );
            }
        }
    }

    /// SET PASSWORD VALIDATE
    public void validateSetPassword(SetPasswordDto dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            LOGGER.warn("Passwords do not match while tries to set");
            throw new UserInvalidDataException(
                    UserErrorType.PASSWORD_SET_DONT_MATCH, dto
            );
        }
        LOGGER.debug("Passwords was set successfully");
    }

    /// CHANGE PASSWORD VALIDATE
    public void validateChangePassword(User user, ChangePasswordDto dto) {
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            LOGGER.warn("Current password is not match with db password");
            throw new UserInvalidDataException(
                    UserErrorType.PASSWORD_CHANGE_INCORRECT_CURRENT, dto
            ); // make password exc
        }
        if (!dto.getNewPassword().equals(dto.getConfirmNewPassword())) {
            LOGGER.warn("New password is not match with confirm password");
            throw new UserInvalidDataException(
                    UserErrorType.PASSWORD_CHANGE_DONT_MATCH, dto
            );
        }


    }
}
