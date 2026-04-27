package ua.edu.epam.travelagency.app.user.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.edu.epam.travelagency.app.user.model.dto.UserFilterDTO;
import ua.edu.epam.travelagency.app.user.model.dto.UserProfileDto;
import ua.edu.epam.travelagency.app.user.model.util.UserRole;
import ua.edu.epam.travelagency.app.user.service.UserService;

@Slf4j
@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    /// view all users
    @GetMapping("/user/list")
    public String showUserList(
            @ModelAttribute("filters") UserFilterDTO filters,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String order,
            Model model
    ) {
        log.debug("Admin access: requested user list. Page: {}, Sort: {}, Filters: {}", pageNo, sort, filters);
        int pageSize = 12;
        Page<UserProfileDto> page = userService.getAllUsersPaginated(pageNo, pageSize, sort, order, filters);

        model.addAttribute("allRoles", UserRole.values());

        model.addAttribute("users", page.getContent());
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", page.getTotalPages());
        model.addAttribute("totalItems", page.getTotalElements());

        model.addAttribute("sortField", sort);
        model.addAttribute("orderField", order);

        return "admin/user/list";
    }

    /// view details bout user
    @GetMapping("/user/{id}")
    public String showUser(@PathVariable Long id, Model model) {
        log.debug("Admin access: viewing details for User ID: {}", id);

        UserProfileDto user = userService.getByIdOrThrow(id);
        model.addAttribute("user", user);
        model.addAttribute("roles", UserRole.values());
        return "admin/user/details";
    }

    /// update user role
    @PostMapping("/user/{id}/role")
    public String updateUserRole(
            @PathVariable Long id,
            @ModelAttribute("user") UserProfileDto user,
            RedirectAttributes redirectAttributes
    ) {
        log.info("Admin Action: Attempting to update role for User ID: {} to {}", id, user.getRole());

        UserProfileDto existing = userService.getByIdOrThrow(id);

        if (existing.getRole() == UserRole.ADMIN) {
            log.warn("Security Alert: Unauthorized attempt to modify an ADMIN's role (Target User ID: {})", id);
            redirectAttributes.addFlashAttribute("message", "Cannot modify role of admin user");
            return "redirect:/admin/user/" + id;
        }

        userService.updateRole(id, user.getRole());

        log.info("Success: Role for User ID {} was updated to {}", id, user.getRole());
        redirectAttributes.addFlashAttribute("message",
                "User role was updated to '" + user.getRole() + "' successfully");

        return "redirect:/admin/user/" + id;

    }

}
