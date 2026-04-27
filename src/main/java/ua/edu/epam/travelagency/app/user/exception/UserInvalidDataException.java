package ua.edu.epam.travelagency.app.user.exception;

import lombok.Getter;
import ua.edu.epam.travelagency.app.user.exception.type.UserErrorType;

@Getter
public class UserInvalidDataException extends RuntimeException {

    private final UserErrorType errorType;
    private final Object dto;

    public UserInvalidDataException(UserErrorType errorType, Object dto) {
        super(errorType.getMessage());
        this.errorType = errorType;
        this.dto = dto;
    }
}
