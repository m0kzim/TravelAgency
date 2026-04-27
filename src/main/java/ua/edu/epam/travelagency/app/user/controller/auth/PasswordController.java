package ua.edu.epam.travelagency.app.user.controller.auth;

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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.edu.epam.travelagency.app.user.exception.UserInvalidDataException;
import ua.edu.epam.travelagency.app.user.model.User;
import ua.edu.epam.travelagency.app.user.model.dto.ChangePasswordDto;
import ua.edu.epam.travelagency.app.user.model.dto.SetPasswordDto;
import ua.edu.epam.travelagency.app.user.model.util.CustomUserResolver;
import ua.edu.epam.travelagency.app.user.service.UserService;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/profile/password")
@PreAuthorize("isAuthenticated()")
public class PasswordController {

    private static final String TEMP_PASSWORD = "$NO_OWN_PASSWORD$";
    private final UserService userService;
    private final CustomUserResolver userResolver;
    private final PasswordEncoder passwordEncoder;

    @GetMapping()
    public String showChangeForm(
            @AuthenticationPrincipal Object principal,
            Model model
    ) {
        User currentUser = userResolver.resolveUser(principal);
        boolean hasOwnPassword = !passwordEncoder.matches(TEMP_PASSWORD, currentUser.getPassword());

        log.debug("User '{}' accessed password management page. Has own password: {}", currentUser.getEmail(), hasOwnPassword);

        if (hasOwnPassword) {
            model.addAttribute("changePassword", new ChangePasswordDto());
            return "auth/password-change";
        } else {
            model.addAttribute("setPassword", new SetPasswordDto());
            return "auth/password-set";
        }
    }

    @PostMapping("/change")
    public String changePassword(
            @Valid @ModelAttribute("changePassword") ChangePasswordDto dto,
            BindingResult bindingResult,
            @AuthenticationPrincipal Object principal,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        User currentUser = userResolver.resolveUser(principal);
        if (bindingResult.hasErrors()) {
            log.warn("Password change validation failed for user: {}", currentUser.getEmail());
            return "auth/password-change";
        }
        try {
            log.info("User '{}' initiated password change", currentUser.getEmail());
            userService.changePassword(currentUser, dto);
            log.info("User '{}' successfully changed password", currentUser.getEmail());
            redirectAttributes.addFlashAttribute("message", "Password changed successfully");
            return "redirect:/profile";
        } catch (UserInvalidDataException ex) {
            log.error("Error during password change for user '{}': {}", currentUser.getEmail(), ex.getMessage());
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/password-change";
        }
    }

    @PostMapping("/set")
    public String setPassword(
            @Valid @ModelAttribute("setPassword") SetPasswordDto dto,
            BindingResult bindingResult,
            @AuthenticationPrincipal Object principal,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        User currentUser = userResolver.resolveUser(principal);

        if (bindingResult.hasErrors()) {
            log.warn("Password set validation failed for user: {}", currentUser.getEmail());
            return "auth/password-set";
        }
        try {
            log.info("User '{}' initiated password set", currentUser.getEmail());
            userService.setPassword(currentUser, dto);
            log.info("User '{}' successfully set password", currentUser.getEmail());
            redirectAttributes.addFlashAttribute("message", "Password set successfully");
            return "redirect:/profile";
        } catch (UserInvalidDataException ex) {
            log.error("Error during password set for user '{}': {}", currentUser.getEmail(), ex.getMessage());
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/password-set";
        }
    }
}