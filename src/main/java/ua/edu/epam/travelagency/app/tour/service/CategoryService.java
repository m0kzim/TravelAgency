package ua.edu.epam.travelagency.app.tour.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ua.edu.epam.travelagency.app.tour.exception.EntityDeleteConflictException;
import ua.edu.epam.travelagency.app.tour.exception.type.DeleteConflictType;
import ua.edu.epam.travelagency.app.tour.exception.type.NameConflictType;
import ua.edu.epam.travelagency.app.tour.model.dto.CategoryDto;
import ua.edu.epam.travelagency.app.tour.model.entity.Category;
import ua.edu.epam.travelagency.app.tour.model.mapper.CategoryMapper;
import ua.edu.epam.travelagency.app.tour.repository.CategoryRepository;
import ua.edu.epam.travelagency.app.tour.repository.TourRepository;
import ua.edu.epam.travelagency.app.tour.service.util.NameFormatter;
import ua.edu.epam.travelagency.app.tour.service.util.NameValidation;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final TourRepository tourRepository;
    private final NameValidation nameValidation;
    private final NameFormatter nameFormatter;

    /// GET ALL EXISTING CATEGORIES
    public List<CategoryDto> getCategoriesDtos() {
        return categoryRepository.findAll()
                .stream().map(categoryMapper::toDto).toList();
    }

    /// FIND CATEGORY OR THROW
    public CategoryDto getDtoByIdOrThrow(Long categoryId) {
        Category category = categoryRepository.findById(categoryId).orElseThrow(
                () -> new EntityNotFoundException("Category with id " + categoryId + " not found")
        );
        return categoryMapper.toDto(category);
    }

    /// CREATE NEW CATEGORY
    public void createNewCategory(CategoryDto dto) {
        String formattedName = nameFormatter.formatName(dto.getName());
        log.info("Attempting to create category: '{}'", formattedName);

        boolean exists = categoryRepository.existsByName(formattedName);

        nameValidation.validateUniqueNameOnCreate(
                NameConflictType.CATEGORY_CREATE,
                formattedName,
                dto.getId(),
                exists
        );
        dto.setName(formattedName);
        Category saved = categoryRepository.save(categoryMapper.toEntity(dto));
        log.info("Category '{}' successfully created with ID: {}", formattedName, saved.getId());
    }

    /// RENAME CATEGORY
    public void renameCategory(CategoryDto dto) {
        String formattedName = nameFormatter.formatName(dto.getName());
        log.info("Attempting to rename category ID: {} to '{}'", dto.getId(), formattedName);

        Long existingId =  categoryRepository.findIdByName(formattedName);

        nameValidation.validateUniqueNameOnUpdate(
                NameConflictType.CATEGORY_UPDATE,
                formattedName,
                dto.getId(),
                existingId
        );

        Category category = categoryRepository.findById(dto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Category not found"));

        category.setName(formattedName);
        categoryRepository.save(category);
        log.info("Category ID: {} successfully renamed to '{}'", dto.getId(), formattedName);
    }

    /// DELETE CATEGORY BY ID
    public void deleteCategoryById(Long id) {
        log.warn("Request to delete category ID: {}", id);
        Category category = categoryRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Category with id " + id + " not found")
        );
        if (tourRepository.existsByCategory_Id(category.getId())) {
            log.error("Conflict: Category ID {} is linked to existing tours", id);
            throw new EntityDeleteConflictException(DeleteConflictType.DELETE_CATEGORY, category.getId());
        }
        categoryRepository.deleteById(id);
        log.info("Category ID: {} deleted successfully", id);
    }

}
