package ua.edu.epam.travelagency.app.tour.exception.type;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum NameConflictType {

    /// CREATE
    CATEGORY_CREATE("Category", "Category with this name already exists", "admin/category/form"),
    ADDITION_CREATE("Tour Addition", "Addition with this name already exists", "admin/addition/form"),
    CITY_CREATE("City", "This city already exists in this country", "admin/location/city-form"),
    COUNTRY_CREATE("Country", "This country already exists", "admin/location/country-form"),

    /// UPDATE
    CATEGORY_UPDATE("Category", "This category name already exists", "admin/category/rename"),
    ADDITION_UPDATE("Tour Addition", "This addition name already exists", "admin/addition/rename"),
    CITY_UPDATE("City", "This city already exists in this country", "admin/location/city-rename"),
    COUNTRY_UPDATE("Country", "This country already exists", "admin/location/country-rename");

    private final String entityType;
    private final String message;
    private final String form;
}
