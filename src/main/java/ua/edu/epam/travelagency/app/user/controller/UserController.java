package ua.edu.epam.travelagency.app.user.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.edu.epam.travelagency.app.user.exception.UserInvalidDataException;
import ua.edu.epam.travelagency.app.user.model.User;
import ua.edu.epam.travelagency.app.user.model.dto.UserProfileDto;
import ua.edu.epam.travelagency.app.user.model.mapper.UserMapper;
import ua.edu.epam.travelagency.app.user.model.util.CustomUserResolver;
import ua.edu.epam.travelagency.app.user.model.util.UserRole;
import ua.edu.epam.travelagency.app.user.service.UserService;

@Slf4j
@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class UserController {

    private static final String TEMP_PASSWORD = "$NO_OWN_PASSWORD$";

    private final UserService userService;
    private final UserMapper userMapper;
    private final CustomUserResolver userResolver;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/profile")
    public String showProfile(@AuthenticationPrincipal Object principal, Model model) {
        User currentUser = userResolver.resolveUser(principal);
        log.debug("User '{}' accessed their profile page", currentUser.getEmail());

        UserProfileDto profileDto = userMapper.toDto(currentUser);

        boolean hasOwnPassword = !passwordEncoder.matches(TEMP_PASSWORD,currentUser.getPassword());

        model.addAttribute("profile", profileDto);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("hasOwnPassword", hasOwnPassword);
        model.addAttribute("admin", UserRole.ADMIN);
        return "user/profile";
    }

    @GetMapping("/profile/edit")
    public String editProfile(@AuthenticationPrincipal Object principal, Model model) {
        User currentUser = userResolver.resolveUser(principal);
        log.debug("User '{}' opened profile editing form", currentUser.getEmail());

        UserProfileDto profileDto = userMapper.toDto(currentUser);
        model.addAttribute("currentUser", profileDto);
        return "user/edit-profile";
    }

    @PostMapping("/profile/edit")
    public String editProfile(
            @Valid @ModelAttribute("currentUser") UserProfileDto profileDto,
            BindingResult bindingResult,
            @AuthenticationPrincipal Object principal,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        User currentUser = userResolver.resolveUser(principal);

        if (bindingResult.hasErrors()) {
            log.warn("Profile update validation failed for user '{}': {}", currentUser.getEmail(), bindingResult.getAllErrors());
            return "user/edit-profile";
        }
        try {
            profileDto.setId(currentUser.getId());
            log.info("User '{}' is attempting to update profile data", currentUser.getEmail());

            boolean changed = userService.editUserProfile(profileDto);

            if (changed) {
                log.info("User '{}' successfully updated their profile", currentUser.getEmail());
                redirectAttributes.addFlashAttribute("message", "Profile updated successfully");
            } else {
                log.debug("User '{}' submitted profile form without changes", currentUser.getEmail());
            }
            return "redirect:/profile";
        } catch (UserInvalidDataException ex) {
            log.error("Data integrity error while updating profile for user '{}': {}", currentUser.getEmail(), ex.getMessage());
            model.addAttribute("errorMessage", ex.getMessage());
            return "user/edit-profile";
        }
    }

    @PostMapping("/profile/delete")
    public String deleteProfile(@AuthenticationPrincipal Object principal) {
        User currentUser = userResolver.resolveUser(principal);

        log.warn("CRITICAL: User '{}' (ID: {}) requested self-deletion", currentUser.getEmail(), currentUser.getId());

        userService.deleteUserProfile(currentUser);

        log.info("Account for user '{}' has been permanently deleted", currentUser.getEmail());
        return "redirect:/";
    }
}
