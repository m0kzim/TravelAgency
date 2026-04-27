package ua.edu.epam.travelagency.app.tour.exception.type;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TourFilterErrorType {
    INVALID_PRICE_RANGE(
            "Price must be from 100 to 100 000",
            "common/tour/list",
            "filterErrorPrice"),
    INVALID_DATE_RANGE(
            "Illegal date range. Start date must be after end date",
            "common/tour/list",
            "filterErrorDates");

    private final String message;
    private final String form;
    private final String type;

}
