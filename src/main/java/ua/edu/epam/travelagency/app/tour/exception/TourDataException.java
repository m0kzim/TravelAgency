package ua.edu.epam.travelagency.app.tour.exception;

import lombok.Getter;
import ua.edu.epam.travelagency.app.tour.exception.type.TourErrorType;
import ua.edu.epam.travelagency.app.tour.model.dto.TourDto;

@Getter
public class TourDataException extends RuntimeException {

    private final TourErrorType errorType;
    private final TourDto dto;

    public TourDataException(TourErrorType errorType, TourDto dto) {
        super(errorType.getMessage());
        this.errorType = errorType;
        this.dto = dto;
    }
}
