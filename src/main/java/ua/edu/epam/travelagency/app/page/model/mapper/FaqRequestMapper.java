package ua.edu.epam.travelagency.app.page.model.mapper;

import org.springframework.stereotype.Component;
import ua.edu.epam.travelagency.app.page.model.FaqRequest;
import ua.edu.epam.travelagency.app.page.model.dto.FaqRequestDto;

@Component
public class FaqRequestMapper {

    public FaqRequestDto toDto(FaqRequest entity){
        return FaqRequestDto.builder()
               .id(entity.getId())
               .email(entity.getEmail())
               .question(entity.getQuestion())
                .answer(entity.getAnswer())
                .answeredBy(entity.getAnsweredBy())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
               .build();
    }
}
