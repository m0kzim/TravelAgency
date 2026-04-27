package ua.edu.epam.travelagency.app.user.service.oauth2;

import lombok.Getter;

import java.util.Map;
@Getter
public abstract class OAuth2UserDetails {

    protected Map<String,Object> attributes;

    public OAuth2UserDetails(Map<String,Object> attributes) {
        this.attributes = attributes;
    }

    public abstract String getFirstName();

    public abstract String getLastName();

    public abstract String getEmail();
}
