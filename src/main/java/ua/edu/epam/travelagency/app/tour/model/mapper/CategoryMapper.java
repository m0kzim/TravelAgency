package ua.edu.epam.travelagency.app.tour.model.mapper;

import org.springframework.stereotype.Component;
import ua.edu.epam.travelagency.app.tour.model.dto.CategoryDto;
import ua.edu.epam.travelagency.app.tour.model.entity.Category;

@Component
public class CategoryMapper {

    public Category toEntity(CategoryDto dto){
        if(dto == null) return null;
        return Category.builder()
                .id(dto.getId())
                .name(dto.getName())
                .build();
    }
    public CategoryDto toDto(Category entity){
        if(entity == null) return null;
        return CategoryDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .build();
    }
}
