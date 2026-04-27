package ua.edu.epam.travelagency.app.tour.exception.type;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DeleteConflictType {
    DELETE_CATEGORY("This category cannot be deleted because it is used in an available tour", "admin/category/list"),
    DELETE_ADDITION("This addition cannot be deleted because it is used in an available tour", "admin/addition/list"),
    DELETE_LOCATION_CITY("This city cannot be deleted because it is used in an available tour", "admin/location/edit"),
    DELETE_LOCATION_COUNTRY("This country cannot be deleted because it is used in an available tour", "admin/location/edit");

    private final String message;
    private final String form;
}
