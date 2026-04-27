package ua.edu.epam.travelagency.app.tour.service.util;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ua.edu.epam.travelagency.app.tour.exception.NameConflictException;
import ua.edu.epam.travelagency.app.tour.exception.type.NameConflictType;

@Component
@RequiredArgsConstructor
public class NameValidation {

    public void validateUniqueNameOnCreate(
            NameConflictType type,
            String formattedName,
            Long id,
            boolean isExist
    ) {
        if (isExist) {
            throw new NameConflictException(
                    type,
                    formattedName,
                    id
            );
        }
    }

    public void validateUniqueNameOnUpdate(
            NameConflictType type,
            String formattedName,
            Long entityId,
            Long existingId
    ) {
        if (existingId != null) {
            if (existingId.equals(entityId)) {
                throw new NameConflictException(
                        type,
                        type.getEntityType() + " already has name '" + formattedName + "'",
                        entityId
                );
            } else {
                throw new NameConflictException(
                        type,
                        formattedName + " name already exists",
                        entityId
                );
            }
        }

    }

}