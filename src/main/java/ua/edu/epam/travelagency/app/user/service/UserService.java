package ua.edu.epam.travelagency.app.user.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ua.edu.epam.travelagency.app.user.model.User;
import ua.edu.epam.travelagency.app.user.model.dto.*;
import ua.edu.epam.travelagency.app.user.model.mapper.UserMapper;
import ua.edu.epam.travelagency.app.user.model.util.UserRole;
import ua.edu.epam.travelagency.app.user.repository.UserRepository;
import ua.edu.epam.travelagency.app.user.service.util.UserDataValidation;
import ua.edu.epam.travelagency.app.user.service.util.UserNameFormatter;
import ua.edu.epam.travelagency.app.user.service.util.UserSpecification;

import java.util.Objects;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class UserService {

    private final UserDataValidation userDataValidation;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final UserNameFormatter nameFormatter;


    private static void refreshUserData(User user) {
        log.debug("Refreshing SecurityContext for user: {}", user.getEmail());
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                user,
                user.getPassword(),
                user.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    private boolean wasChangedUserData(UserProfileDto profile, User existingUser) {
        boolean changed = false;
        String formattedFirst = nameFormatter.format(profile.getFirstName());
        String formattedLast = nameFormatter.format(profile.getLastName());
        String trimmedEmail = profile.getEmail();

        if (!Objects.equals(formattedFirst, existingUser.getFirstName())) {
            log.trace("User ID {}: first name changed to {}", existingUser.getId(), formattedFirst);
            existingUser.setFirstName(formattedFirst);
            changed = true;
        }

        if (!Objects.equals(formattedLast, existingUser.getLastName())) {
            log.trace("User ID {}: last name changed to {}", existingUser.getId(), formattedLast);
            existingUser.setLastName(formattedLast);
            changed = true;
        }

        if (!Objects.equals(trimmedEmail, existingUser.getEmail())) {
            log.info("User ID {}: email update request from {} to {}", existingUser.getId(), existingUser.getEmail(), trimmedEmail);
            existingUser.setEmail(trimmedEmail);
            changed = true;
        }

        return changed;
    }


    /// REGISTER USER
    public void registerUser(UserRegisterDto registerDto) {
        log.info("Initiating registration for email: {}", registerDto.getEmail());
        userDataValidation.validateRegister(registerDto);

        User user = userMapper.toEntity(registerDto);
        user.setPassword(passwordEncoder.encode(registerDto.getPassword()));

        User saved = userRepository.save(user);
        log.info("User successfully registered with ID: {}", saved.getId());

    }

    /// EDIT USER
    public boolean editUserProfile(UserProfileDto userToEdit) {
        log.debug("Processing profile edit for User ID: {}", userToEdit.getId());
        userDataValidation.validateEdit(userToEdit);

        User existing = userRepository.findById(userToEdit.getId())
                .orElseThrow(() -> {
                    log.error("Failed to edit profile: User ID {} not found", userToEdit.getId());
                    return new EntityNotFoundException("User not found");
                });

        if (!wasChangedUserData(userToEdit, existing)) {
            log.info("No changes detected for User ID: {}. Skipping update.", userToEdit.getId());
            return false;
        }

        userRepository.save(existing);
        log.info("Profile updated successfully for User ID: {}", existing.getId());

        refreshUserData(existing);
        return true;
    }

    /// SET PASSWORD
    public void setPassword(User user, SetPasswordDto dto) {
        log.info("Setting new password for User ID: {}", user.getId());
        userDataValidation.validateSetPassword(dto);

        user.setPassword(passwordEncoder.encode(dto.getConfirmPassword()));
        userRepository.save(user);

        log.info("Password set successfully for User ID: {}", user.getId());
        refreshUserData(user);
    }

    /// CHANGE PASSWORD
    public void changePassword(User user, ChangePasswordDto dto) {
        log.info("Changing password for User ID: {}", user.getId());
        userDataValidation.validateChangePassword(user, dto);

        user.setPassword(passwordEncoder.encode(dto.getConfirmNewPassword()));
        userRepository.save(user);

        log.info("Password changed successfully for User ID: {}", user.getId());
        refreshUserData(user);
    }

    /// check booking pre delete
    public void deleteUserProfile(User user) {
        log.warn("PERMANENT DELETE request for User ID: {} (Email: {})", user.getId(), user.getEmail());
        userRepository.deleteById(user.getId());
        SecurityContextHolder.clearContext();
        log.info("User ID: {} deleted and SecurityContext cleared", user.getId());
    }

    /// GET ALL USER PAGED AND FILTERED
    public Page<UserProfileDto> getAllUsersPaginated(int pageNo, int pageSize, String sortBy, String sortDirection, UserFilterDTO filters) {

        log.debug("Admin fetching users page {} with filters: {}", pageNo, filters);

        Sort sort = sortDirection.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        PageRequest pageRequest = PageRequest.of(pageNo - 1, pageSize, sort);
        Specification<User> spec = UserSpecification.filterUser(filters);

        return userRepository.findAll(spec, pageRequest).map(userMapper::toDto);
    }

    /// GET USER BY ID OR THROW
    public UserProfileDto getByIdOrThrow(Long id) {
        return userRepository.findById(id)
                .map(userMapper::toDto)
                .orElseThrow(() -> {
                    log.warn("User with ID {} not found", id);
                    return new EntityNotFoundException("User not found");
                });
    }

    /// UPDATE USER ROLE
    public void updateRole(Long id, UserRole role) {
        log.warn("ADMIN ACTION: Changing Role for User ID: {} to {}", id, role);
        User user = userRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("User not found")
        );
        UserRole oldRole = user.getRole();
        user.setRole(role);
        userRepository.save(user);
        log.info("Role for User ID {} changed from {} to {}", id, oldRole, role);
    }
}
