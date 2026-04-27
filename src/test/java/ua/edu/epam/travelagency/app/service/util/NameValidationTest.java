package ua.edu.epam.travelagency.app.service.util;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ua.edu.epam.travelagency.app.tour.exception.NameConflictException;
import ua.edu.epam.travelagency.app.tour.exception.type.NameConflictType;
import ua.edu.epam.travelagency.app.tour.service.util.NameValidation;

class NameValidationTest {

    private final NameValidation nameValidation = new NameValidation();

    @Test
    void validateUniqueNameOnCreate_ShouldThrow_WhenNameExists() {
        NameConflictType type = NameConflictType.CATEGORY_CREATE;
        String name = "Test";

        NameConflictException exc = Assertions.assertThrows(NameConflictException.class, () -> {
            nameValidation.validateUniqueNameOnCreate(type,name,1L,true);
        });

        Assertions.assertEquals(name, exc.getMessage());
    }

    @Test
    void validateUniqueNameOnCreate_ShouldNotThrow_WhenNameDoesNotExists() {
        NameConflictType type = NameConflictType.CATEGORY_CREATE;
        String name = "Test";

        Assertions.assertDoesNotThrow(() -> {
            nameValidation.validateUniqueNameOnCreate(type,name,1L,false);
        });
    }

    @Test
    void validateUniqueNameOnUpdate_ShouldThrow_WhenIdsEquals() {
        NameConflictType type = NameConflictType.CATEGORY_CREATE;
        String name = "Test";

        NameConflictException exc = Assertions.assertThrows(NameConflictException.class, () -> {
            nameValidation.validateUniqueNameOnUpdate(type,name,1L,1L);
        });

        String expectedMsg = type.getEntityType() + " already has name '" + name + "'";
        Assertions.assertEquals(expectedMsg, exc.getMessage());
    }

    @Test
    void validateUniqueNameOnUpdate_ShouldThrow_WhenIdsDifferent() {
        NameConflictType type = NameConflictType.CATEGORY_CREATE;
        String name = "Test";

        NameConflictException exc = Assertions.assertThrows(NameConflictException.class, () -> {
            nameValidation.validateUniqueNameOnUpdate(type,name,1L,100L);
        });

        String expectedMsg = name + " name already exists";
        Assertions.assertEquals(expectedMsg, exc.getMessage());
    }

    @Test
    void validateUniqueNameOnUpdate_ShouldNotThrow_WhenExistingIdIsNull() {
        NameConflictType type = NameConflictType.CATEGORY_CREATE;
        String name = "Test";

       Assertions.assertDoesNotThrow(() -> {
           nameValidation.validateUniqueNameOnUpdate(type,name,1L,null);
       });
    }

}