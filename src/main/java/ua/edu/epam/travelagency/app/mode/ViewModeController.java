package ua.edu.epam.travelagency.app.mode;

import jakarta.servlet.http.HttpSession;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.edu.epam.travelagency.app.user.model.util.UserRole;

@Controller
@PreAuthorize("hasRole('ADMIN')")
public class ViewModeController {

    @PostMapping("/mode/admin")
    public String getAdminView(
            Authentication auth,
            HttpSession session,
            RedirectAttributes attributes,
            @RequestHeader(value = "Referer",required = false) String referer
    ) {
        boolean isAdmin = AuthorityUtils.authorityListToSet(
                auth.getAuthorities()).contains(UserRole.ADMIN.getRole());

        if (!isAdmin) {
            return "redirect:/";
        }

        session.setAttribute("viewMode", UserRole.ADMIN.name());
        attributes.addFlashAttribute("navMessage", "Switched to admin view");
        return "redirect:" + (referer != null ? referer : "/");
    }

    @PostMapping("/mode/user")
    public String getUserView(
            HttpSession session,
            RedirectAttributes attributes,
            @RequestHeader(value = "Referer",required = false) String referer
    ){
        session.setAttribute("viewMode", UserRole.USER.name());
        attributes.addFlashAttribute("navMessage", "Switched to user view");
        return "redirect:" + (referer != null ? referer : "/");
    }
}
