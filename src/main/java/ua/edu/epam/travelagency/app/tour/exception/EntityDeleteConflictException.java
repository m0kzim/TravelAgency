package ua.edu.epam.travelagency.app.tour.exception;

import lombok.Getter;
import ua.edu.epam.travelagency.app.tour.exception.type.DeleteConflictType;

@Getter
public class EntityDeleteConflictException extends RuntimeException {
    private final DeleteConflictType deleteConflictType;
    private final Long entityId;

    public EntityDeleteConflictException(DeleteConflictType deleteConflictType, Long entityId) {
        super(deleteConflictType.getMessage());
        this.deleteConflictType = deleteConflictType;
        this.entityId = entityId;
    }
}
