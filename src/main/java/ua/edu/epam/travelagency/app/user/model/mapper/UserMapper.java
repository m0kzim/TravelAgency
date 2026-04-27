package ua.edu.epam.travelagency.app.user.model.mapper;

import org.springframework.stereotype.Component;
import ua.edu.epam.travelagency.app.user.model.User;
import ua.edu.epam.travelagency.app.user.model.dto.UserProfileDto;
import ua.edu.epam.travelagency.app.user.model.dto.UserRegisterDto;

@Component
public class UserMapper {

    public User toEntity(UserRegisterDto dto) {
        if (dto == null) {
            return null;
        }
        return User.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .password(dto.getPassword())
                .build();
    }
    public User toEntity(UserProfileDto dto) {
        if (dto == null) {
            return null;
        }
        return User.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .build();
    }

    public UserProfileDto toDto(User entity) {
        if (entity == null) {
            return null;
        }
        return UserProfileDto.builder()
                .id(entity.getId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .email(entity.getEmail())
                .role(entity.getRole())
                .authProvider(entity.getProvider())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
