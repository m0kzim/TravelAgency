package ua.edu.epam.travelagency.app.reservation.model.util;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReservationStatus {
    PENDING("Waiting for confirmation"),

    CONFIRMED("Confirmed"),
    REJECTED("Rejected"),

    CANCELLED("Canceled"),

    COMPLETED("Completed");

    private String value;

    ReservationStatus(String value) {
        this.value = value;
    }
}
