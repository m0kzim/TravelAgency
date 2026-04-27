package ua.edu.epam.travelagency.app.user.exception.type;

import lombok.Getter;

@Getter
public enum UserErrorType {
    /// REGISTER
    REGISTER_EMAIL_ALREADY_TAKEN(
            "This email is already in use, try another one",
            "auth/register"
    ),
    REGISTER_PASSWORD_DONT_MATCH(
            "Passwords dont match",
            "auth/register"
    ),

    /// EDIT
    EDIT_EMAIL_ALREADY_TAKEN(
            "This email already in use, try another one",
            "user/edit-profile"
    ),

    /// SET PASSWORD
    PASSWORD_SET_DONT_MATCH(
            "Passwords dont match",
            "auth/password-set"
    ),

    /// CHANGE PASSWORD
    PASSWORD_CHANGE_INCORRECT_CURRENT(
            "Incorrect current password",
            "auth/password-change"
    ),
    PASSWORD_CHANGE_DONT_MATCH(
            "Passwords dont match",
            "auth/password-change"
    );

    private final String message;
    private final String form;

    UserErrorType(String message, String form) {
        this.message = message;
        this.form = form;
    }
}
