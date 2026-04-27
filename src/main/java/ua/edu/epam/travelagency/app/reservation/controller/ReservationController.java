package ua.edu.epam.travelagency.app.reservation.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
import ua.edu.epam.travelagency.app.user.model.User;
import ua.edu.epam.travelagency.app.user.model.util.CustomUserResolver;

import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/reservation")
@PreAuthorize("isAuthenticated()")
public class ReservationController {

    private final ReservationService reservationService;
    private final CustomUserResolver userResolver;

    private void addUserReservationsDetails(Model model, User currentUser) {
        List<ReservationDto> activeReservations = reservationService.getActiveReservationDtos(currentUser.getId());
        List<ReservationDto> completedReservations = reservationService.getCompletedReservationDtos(currentUser.getId());
        List<ReservationDto> canceledReservations = reservationService.getCanceledReservationDtos(currentUser.getId());
        List<ReservationDto> rejectedReservations = reservationService.getRejectedReservationDtos(currentUser.getId());

        model.addAttribute("active", activeReservations);
        model.addAttribute("completed", completedReservations);
        model.addAttribute("canceled", canceledReservations);
        model.addAttribute("rejected", rejectedReservations);
        model.addAttribute("statuses", ReservationStatus.values());
        model.addAttribute("pending", ReservationStatus.PENDING);
    }

    /// GET USER RESERVATIONS
    @GetMapping("/my")
    public String showMyReservations(
            @AuthenticationPrincipal Object principal,
            Model model
    ) {
        User currentUser = userResolver.resolveUser(principal);
        log.debug("Fetching reservations for user: {}", currentUser.getEmail());
        addUserReservationsDetails(model, currentUser);

        return "common/reservation/my-reservations";
    }

    /// RESERVE TOUR
    @PostMapping("/reserve/{tourId}")
    public String createReservation(
            @PathVariable Long tourId,
            @AuthenticationPrincipal Object principal,
            RedirectAttributes redirectAttributes
    ) {
        User currentUser = userResolver.resolveUser(principal);

        try {
            log.info("User {} initiated reservation for tour ID: {}", currentUser.getEmail(), tourId);
            ReservationDto reservationDto = reservationService.createReservation(currentUser.getId(), tourId);
            redirectAttributes.addFlashAttribute("message", "Reservation created for tour: " + reservationDto.getTourTitle());
        } catch (ReservationException ex) {
            log.warn("Reservation failed for user {}: {}", currentUser.getEmail(), ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/reservation/my";
    }

    /// CANCEL RESERVATION
    @PostMapping("/cancel/{reservationId}")
    public String cancelReservation(
            @PathVariable Long reservationId,
            @AuthenticationPrincipal Object principal,
            RedirectAttributes redirectAttributes
    ) {
        User currentUser = userResolver.resolveUser(principal);

        try {
            log.info("User {} requested cancellation of reservation ID: {}", currentUser.getEmail(), reservationId);
            reservationService.cancelReservation(currentUser, reservationId);
            redirectAttributes.addFlashAttribute("message", "Reservation cancelled.");
        } catch (ReservationException ex) {
            log.error("Error during cancellation for user {}: {}", currentUser.getEmail(), ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/reservation/my";
    }

    /// CLEAR CANCELED RESERVATIONS
    @PostMapping("/clear-canceled")
    public String clearCanceledReservations(
            @AuthenticationPrincipal Object principal,
            RedirectAttributes redirectAttributes
    ) {
        User currentUser = userResolver.resolveUser(principal);
        log.info("User {} is clearing their canceled reservations", currentUser.getEmail());
        reservationService.clearCanceledReservations(currentUser.getId());
        redirectAttributes.addFlashAttribute("message", "Canceled reservations cleared!");
        return "redirect:/reservation/my";
    }
}
