package ua.edu.epam.travelagency.app.user;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.EmbeddedDatabaseConnection;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import ua.edu.epam.travelagency.app.user.model.User;
import ua.edu.epam.travelagency.app.user.model.dto.ChangePasswordDto;
import ua.edu.epam.travelagency.app.user.model.dto.SetPasswordDto;
import ua.edu.epam.travelagency.app.user.model.dto.UserProfileDto;
import ua.edu.epam.travelagency.app.user.model.dto.UserRegisterDto;
import ua.edu.epam.travelagency.app.user.model.mapper.UserMapper;
import ua.edu.epam.travelagency.app.user.model.util.UserRole;
import ua.edu.epam.travelagency.app.user.repository.UserRepository;
import ua.edu.epam.travelagency.app.user.service.UserService;


@SpringBootTest
@AutoConfigureTestDatabase(connection = EmbeddedDatabaseConnection.H2)
@Transactional
class UserServiceTest {

    @Autowired private UserService userService;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private UserMapper userMapper;

    private User testUser;
    private final String INITIAL_PASSWORD = "OldSecurePassword";

    @BeforeEach
    void setUpTestUser() {
        User user = new User();
        user.setEmail("test@user.com");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setRole(UserRole.USER);
        user.setPassword(passwordEncoder.encode(INITIAL_PASSWORD));
        testUser = userRepository.save(user);
    }


    @Test
    void registerUser_ShouldCreateNewUserInDatabase() {
        UserRegisterDto registerDto = new UserRegisterDto(
                "New", "User", "new@example.com", "Password123", "Password123"
        );

        userService.registerUser(registerDto);

        User savedUser = userRepository.findByEmail("new@example.com").orElse(null);
        Assertions.assertThat(savedUser).isNotNull();
        Assertions.assertThat(savedUser.getFirstName()).isEqualTo("New");
        Assertions.assertThat(savedUser.getRole()).isEqualTo(UserRole.USER);
        Assertions.assertThat(passwordEncoder.matches("Password123", savedUser.getPassword())).isTrue();
    }

    @Test
    void getByIdOrThrow_ShouldReturnDtoWhenUserFound() {
        UserProfileDto result = userService.getByIdOrThrow(testUser.getId());

        Assertions.assertThat(result).isNotNull();
        Assertions.assertThat(result.getEmail()).isEqualTo(testUser.getEmail());
    }

    @Test
    void getByIdOrThrow_ShouldThrowIfNotFound() {
        Assertions.assertThatThrownBy(() -> userService.getByIdOrThrow(999L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void editUserProfile_ShouldUpdateFields() {
        UserProfileDto updatedDto = userMapper.toDto(testUser);
        updatedDto.setFirstName("Jane");
        updatedDto.setEmail("jane.doe@update.com");

        boolean wasChanged = userService.editUserProfile(updatedDto);

        Assertions.assertThat(wasChanged).isTrue();
        User updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        Assertions.assertThat(updatedUser.getFirstName()).isEqualTo("Jane");
        Assertions.assertThat(updatedUser.getEmail()).isEqualTo("jane.doe@update.com");
    }

    @Test
    void editUserProfile_ShouldReturnFalseIfNoDataChanged() {
        UserProfileDto sameDto = userMapper.toDto(testUser);

        boolean wasChanged = userService.editUserProfile(sameDto);

        Assertions.assertThat(wasChanged).isFalse();
    }

    @Test
    void setPassword_ShouldSetPassword() {
        String newPass = "NewSecurePassword123";
        SetPasswordDto dto = new SetPasswordDto(newPass, newPass);

        userService.setPassword(testUser, dto);

        User updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        Assertions.assertThat(passwordEncoder.matches(newPass, updatedUser.getPassword())).isTrue();
    }

    @Test
    void changePassword_ShouldChangePassword() {

        String newPass = "NewSecurePassword123";
        ChangePasswordDto dto = new ChangePasswordDto(INITIAL_PASSWORD, newPass, newPass);

        userService.setPassword(testUser, new SetPasswordDto(INITIAL_PASSWORD, INITIAL_PASSWORD));

        userService.changePassword(testUser, dto);

        User updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        Assertions.assertThat(passwordEncoder.matches(newPass, updatedUser.getPassword())).isTrue();
    }

    @Test
    void updateRole_ShouldChangeUserRole() {
        userService.updateRole(testUser.getId(), UserRole.ADMIN);

        User updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        Assertions.assertThat(updatedUser.getRole()).isEqualTo(UserRole.ADMIN);
    }
}