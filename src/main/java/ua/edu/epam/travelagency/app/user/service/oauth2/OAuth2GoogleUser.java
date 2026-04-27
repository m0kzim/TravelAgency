package ua.edu.epam.travelagency.app.user.service.oauth2;

import lombok.Getter;

import java.util.Map;

@Getter
public class OAuth2GoogleUser extends OAuth2UserDetails{


    public OAuth2GoogleUser(Map<String, Object> attributes) {
        super(attributes);
    }

    @Override
    public String getFirstName() {
        String fullName = attributes.get("name").toString();
        return fullName.contains(" ")
                ? fullName.substring(0,fullName.indexOf(" "))
                : fullName;
    }

    @Override
    public String getLastName() {
        return attributes.get("family_name").toString();
    }

    @Override
    public String getEmail() {
        return attributes.get("email").toString();
    }
}
