package ua.edu.epam.travelagency.app.user.controller.auth;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ua.edu.epam.travelagency.app.user.model.dto.UserLoginDto;


@Slf4j
@Controller
@RequestMapping("/login")
public class LoginController {

    @ModelAttribute("userLoginDto")
    public UserLoginDto userLoginDto() {
        return new UserLoginDto();
    }

    @GetMapping
    public String showLoginForm() {
        log.debug("Displaying login form");
        return "auth/login";
    }

    @PostMapping
    public String processLogin(
            @Valid @ModelAttribute("userLoginDto") UserLoginDto userLoginDto,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            log.warn("Login form validation failed for email: {}", userLoginDto.getEmail());
            userLoginDto.setEmail("");
            userLoginDto.setPassword("");
            return "auth/login";
        }

        log.info("Forwarding login request to Spring Security for user: {}", userLoginDto.getEmail());
        return "forward:/perform_login";
    }
}