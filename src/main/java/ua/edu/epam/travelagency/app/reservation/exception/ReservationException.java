package ua.edu.epam.travelagency.app.reservation.exception;

import lombok.Getter;
import ua.edu.epam.travelagency.app.reservation.exception.type.ReservationErrorType;

@Getter
public class ReservationException extends RuntimeException {
    private final ReservationErrorType errorType;
    private final Long id;

    public ReservationException(ReservationErrorType errorType, Long id) {
        super(errorType.getMessage());
        this.errorType = errorType;
        this.id = id;
    }

    public ReservationException(ReservationErrorType errorType) {
        super(errorType.getMessage());
        this.errorType = errorType;
        this.id = null;
    }
}
