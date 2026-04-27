package ua.edu.epam.travelagency.app.reservation.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.edu.epam.travelagency.app.reservation.exception.ReservationException;
import ua.edu.epam.travelagency.app.reservation.model.dto.ReservationDto;
import ua.edu.epam.travelagency.app.reservation.model.util.ReservationStatus;
import ua.edu.epam.travelagency.app.reservation.service.ReservationService;

import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/reservation")
@PreAuthorize("hasRole('ADMIN')")
public class AdminReservationController {

    private final ReservationService reservationService;

    /// GET ALL RESERVATION WITH INFO
    @GetMapping("/list")
    public String reservationList(Model model) {
        log.debug("Admin accessing full reservation list");
        List<ReservationDto> active = reservationService.getActiveReservationDtos();
        List<ReservationDto> inactive = reservationService.getInactiveReservationDtos();
        model.addAttribute("active", active);
        model.addAttribute("inactive", inactive);
        model.addAttribute("pending",ReservationStatus.PENDING);
        return "admin/reservation/list";
    }

    /// CONFIRM RESERVATION
    @PostMapping("/confirm/{reservationId}")
    public String reservationConfirm(
            @PathVariable Long reservationId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            log.info("Admin action: Confirming reservation ID {}", reservationId);
            reservationService.updateReservationStatus(reservationId, ReservationStatus.CONFIRMED);
            redirectAttributes.addFlashAttribute("message", "Reservation successfully confirmed!");
        } catch (ReservationException ex) {
            log.error("Failed to confirm reservation {}: {}", reservationId, ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/reservation/list";
    }

    /// REJECT RESERVATION
    @PostMapping("/reject/{reservationId}")
    public String reservationReject(
            @PathVariable Long reservationId,
            RedirectAttributes redirectAttributes
    ){
        try {
            log.info("Admin: Rejecting reservation ID {}", reservationId);
            reservationService.updateReservationStatus(reservationId, ReservationStatus.REJECTED);
            redirectAttributes.addFlashAttribute("message", "Reservation successfully rejected!");
        } catch (ReservationException ex) {
            log.error("Failed to reject reservation {}: {}", reservationId, ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/reservation/list";
    }

    /// CLEAR INACTIVE RESERVATIONS
    @PostMapping("/clear-inactive")
    public String reservationClearInactive(
            RedirectAttributes redirectAttributes
    ){
        log.warn("Admin: clearing of all inactive reservations");
        reservationService.clearInactiveReservation();
        redirectAttributes.addFlashAttribute("message", "Inactive reservation successfully cleared!");
        return "redirect:/admin/reservation/list";
    }


}
