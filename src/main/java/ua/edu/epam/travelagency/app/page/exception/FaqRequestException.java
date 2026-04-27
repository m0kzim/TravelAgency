package ua.edu.epam.travelagency.app.page.exception;

import lombok.Getter;

@Getter
public class FaqRequestException extends RuntimeException {

    public FaqRequestException(String message) {
        super(message);
    }

}
