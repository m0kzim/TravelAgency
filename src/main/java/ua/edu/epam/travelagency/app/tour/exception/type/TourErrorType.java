package ua.edu.epam.travelagency.app.tour.exception.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TourErrorType {

    /// CREATE EXCEPTION
    CREATE_CATEGORY_NOT_SELECTED(
            "Tour must include category",
            "categoryError",
            "admin/tour/form",
            "newTour"
    ),
    CREATE_COUNTRY_NOT_SELECTED(
            "Tour must include country",
            "countryError",
            "admin/tour/form",
            "newTour"
    ),
    CREATE_CITY_NOT_SELECTED(
            "Tour must include city",
            "cityError",
            "admin/tour/form",
            "newTour"
    ),
    CREATE_INVALID_DATES(
            "Invalid tour date. Start must be before end date",
            "dateError",
            "admin/tour/form",
            "newTour"
    ),
    CREATE_ILLEGAL_DURATION(
            "Illegal tour duration. Duration must be from 3 to 365 days",
            "durationError",
            "admin/tour/form",
            "newTour"
    ),

    /// UPDATE EXCEPTION
    UPDATE_CATEGORY_NOT_SELECTED(
            "Tour must include category",
            "categoryError",
            "admin/tour/edit",
            "tour"
    ),
    UPDATE_COUNTRY_NOT_SELECTED(
            "Tour must include country",
            "countryError",
            "admin/tour/edit",
            "tour"
    ),
    UPDATE_CITY_NOT_SELECTED(
            "Tour must include city",
            "cityError",
            "admin/tour/edit",
            "tour"
    ),
    UPDATE_INVALID_DATES(
            "Invalid tour date. Start must be before end date",
            "dateError",
            "admin/tour/edit",
            "tour"
    ),
    UPDATE_ILLEGAL_DURATION(
            "Illegal tour duration. Duration must be from 3 to 365 days",
            "durationError",
            "admin/tour/edit",
            "tour"
    );

    private final String message;
    private final String type;
    private final String form;
    private final String attributeName;
}
