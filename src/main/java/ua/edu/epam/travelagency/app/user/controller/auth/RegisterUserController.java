package ua.edu.epam.travelagency.app.user.controller.auth;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import ua.edu.epam.travelagency.app.user.exception.UserInvalidDataException;
import ua.edu.epam.travelagency.app.user.model.dto.UserRegisterDto;
import ua.edu.epam.travelagency.app.user.service.UserService;

@Slf4j
@Controller
public class RegisterUserController {

    private final UserService userService;

    public RegisterUserController(UserService userService) {
        this.userService = userService;
    }

    /// Register user
    @GetMapping("/register")
    public String register(Model model){
        log.debug("Displaying registration page");
        model.addAttribute("newUser", new UserRegisterDto());
        return "auth/register";
    }


    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("newUser") UserRegisterDto dto,
                           BindingResult bindingResult,
                           Model model) {
        if (bindingResult.hasErrors()) {
            log.warn("Registration validation failed for email: {}", dto.getEmail());
            return "auth/register";
        }
        try {
            log.info("Attempting to register new user with email: {}", dto.getEmail());
            userService.registerUser(dto);
            log.info("New user registered successfully: {}", dto.getEmail());
            return "redirect:/login";
        } catch (UserInvalidDataException ex) {
            log.error("Registration failed for email {}: {}", dto.getEmail(), ex.getMessage());
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/register";
        }
    }

}
