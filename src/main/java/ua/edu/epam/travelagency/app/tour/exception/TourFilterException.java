package ua.edu.epam.travelagency.app.tour.exception;

import lombok.Getter;
import ua.edu.epam.travelagency.app.tour.exception.type.TourFilterErrorType;

@Getter
public class TourFilterException extends RuntimeException {
    private final TourFilterErrorType errorType;

    public TourFilterException(TourFilterErrorType errorType) {
        super(errorType.getMessage());
        this.errorType = errorType;
    }
}
