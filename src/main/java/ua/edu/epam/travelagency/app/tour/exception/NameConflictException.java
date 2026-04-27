package ua.edu.epam.travelagency.app.tour.exception;

import lombok.Getter;
import ua.edu.epam.travelagency.app.tour.exception.type.NameConflictType;

@Getter
public class NameConflictException extends RuntimeException {

    private final NameConflictType nameConflictType;
    private final Long entityId;

    public NameConflictException(NameConflictType nameConflictType, String subMessage,Long entityId) {
        super(subMessage);
        this.nameConflictType = nameConflictType;
        this.entityId = entityId;
    }

}
