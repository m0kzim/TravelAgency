package ua.edu.epam.travelagency.app.reservation.exception.type;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.ui.Model;
import ua.edu.epam.travelagency.app.reservation.model.dto.ReservationDto;
import ua.edu.epam.travelagency.app.reservation.model.util.ReservationStatus;
import ua.edu.epam.travelagency.app.reservation.service.ReservationService;
import ua.edu.epam.travelagency.app.tour.model.dto.TourViewDto;
import ua.edu.epam.travelagency.app.tour.service.TourService;

import java.util.List;

@Getter
@RequiredArgsConstructor
public enum ReservationErrorType {

    ALREADY_EXISTS(
            "You already reserve this tour",
            "common/tour/details"
    ){
        @Override
        public void fillModel(Model model, Long entityId, ReservationService reservationService, TourService tourService) {
            TourViewDto tour = tourService.getViewById(entityId);
            model.addAttribute("tour", tour);
        }
    },
    CANNOT_CANCEL(
            "This reservation already confirmed. You cannot cancel this tour confirmed reservation",
            "common/reservation/my-reservation"
    ){
        @Override
        public void fillModel(Model model, Long entityId, ReservationService reservationService, TourService tourService) {

            List<ReservationDto> activeReservations = reservationService.getActiveReservationDtos(entityId);
            List<ReservationDto> canceledReservations = reservationService.getCanceledReservationDtos(entityId);

            model.addAttribute("active", activeReservations);
            model.addAttribute("canceled", canceledReservations);
            model.addAttribute("statuses", ReservationStatus.values());
        }
    },
    STATUS_NOT_CHANGEABLE(
            "Cannot change status of completed/canceled/confirmed reservation",
            "admin/reservation/list"
    ){
        @Override
        public void fillModel(Model model, Long entityId, ReservationService reservationService, TourService tourService) {
            List<ReservationDto> reservations = reservationService.getAllReservationDtos();
            model.addAttribute("reservations", reservations);
            model.addAttribute("pending", ReservationStatus.PENDING);
        }
    },
    NOT_ALLOWED(
            "Something went wrong... try another way",
            "common/reservation/my-reservations"
    ){
        @Override
        public void fillModel(Model model, Long entityId, ReservationService reservationService, TourService tourService) {
            List<ReservationDto> activeReservations = reservationService.getActiveReservationDtos(entityId);
            List<ReservationDto> canceledReservations = reservationService.getCanceledReservationDtos(entityId);

            model.addAttribute("active", activeReservations);
            model.addAttribute("canceled", canceledReservations);
            model.addAttribute("statuses", ReservationStatus.values());
        }
    };

    private final String message;
    private final String form;


    public abstract void fillModel(
            Model model, Long entityId, ReservationService reservationService, TourService  tourService
    );

}
