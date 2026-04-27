package ua.edu.epam.travelagency.app.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.edu.epam.travelagency.app.tour.exception.EntityDeleteConflictException;
import ua.edu.epam.travelagency.app.tour.exception.NameConflictException;
import ua.edu.epam.travelagency.app.tour.exception.type.NameConflictType;
import ua.edu.epam.travelagency.app.tour.model.dto.CategoryDto;
import ua.edu.epam.travelagency.app.tour.model.entity.Category;
import ua.edu.epam.travelagency.app.tour.model.mapper.CategoryMapper;
import ua.edu.epam.travelagency.app.tour.repository.CategoryRepository;
import ua.edu.epam.travelagency.app.tour.repository.TourRepository;
import ua.edu.epam.travelagency.app.tour.service.CategoryService;
import ua.edu.epam.travelagency.app.tour.service.util.NameFormatter;
import ua.edu.epam.travelagency.app.tour.service.util.NameValidation;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @InjectMocks
    private CategoryService categoryService;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private TourRepository tourRepository;

    @Mock
    private NameValidation nameValidation;

    @Mock
    private NameFormatter nameFormatter;

    private final String incorrectName = "   TeST1   ";
    private final String formattedName = "Test1";

    private CategoryDto categoryDto;
    private Category categoryEntity;


    @BeforeEach
    void setUp() {
        categoryDto = CategoryDto.builder().name(incorrectName).build();
        categoryEntity = Category.builder().id(1L).name("Test1").build();
    }


    /// CREATE
    @Test
    void createCategory_shouldFormatValidateAndSave() {
        when(nameFormatter.formatName(anyString())).thenReturn(formattedName);
        when(categoryRepository.existsByName(formattedName)).thenReturn(false);
        when(categoryMapper.toEntity(any(CategoryDto.class))).thenReturn(categoryEntity);
        when(categoryRepository.save(any(Category.class))).thenReturn(categoryEntity);

        categoryService.createNewCategory(categoryDto);

        assertEquals(formattedName, categoryDto.getName());

        verify(nameFormatter).formatName(incorrectName);
        verify(categoryRepository).existsByName(formattedName);
        verify(nameValidation).validateUniqueNameOnCreate(
                NameConflictType.CATEGORY_CREATE,
                formattedName,
                categoryDto.getId(),
                false
        );

        verify(categoryRepository).save(categoryEntity);
    }

    @Test
    void createCategory_shouldThrowNameConflictException_WhenNameAlreadyExists() {

        Category existingCategory = Category.builder().id(2L).name(formattedName).build();

        when(nameFormatter.formatName(anyString())).thenReturn(formattedName);
        when(categoryRepository.existsByName(formattedName)).thenReturn(true);

        doThrow(
                new NameConflictException(
                        NameConflictType.CATEGORY_CREATE,
                        "Name already exists",
                        existingCategory.getId()
                )
        ).when(nameValidation).validateUniqueNameOnCreate(
                eq(NameConflictType.CATEGORY_CREATE),
                eq(formattedName),
                eq(categoryDto.getId()),
                eq(true)
        );

        NameConflictException exc = assertThrows(NameConflictException.class, () -> categoryService.createNewCategory(categoryDto));
        assertEquals(NameConflictType.CATEGORY_CREATE, exc.getNameConflictType());

        verify(nameValidation).validateUniqueNameOnCreate(
                NameConflictType.CATEGORY_CREATE,
                formattedName,
                categoryDto.getId(),
                true
        );

        verify(categoryRepository, never()).save(any());
    }


    /// RENAME
    @Test
    void renameCategory_shouldFormatValidateAndSave() {
        categoryDto.setId(1L);
        categoryDto.setName("NewTESTname  ");

        String formatted = "Newtestname";

        when(nameFormatter.formatName("NewTESTname  ")).thenReturn(formatted);
        when(categoryRepository.findIdByName(formatted)).thenReturn(null);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(categoryEntity));

        categoryService.renameCategory(categoryDto);

        verify(nameFormatter).formatName("NewTESTname  ");
        verify(categoryRepository).findIdByName(formatted);

        verify(nameValidation).validateUniqueNameOnUpdate(
                NameConflictType.CATEGORY_UPDATE,
                formatted,
                categoryDto.getId(),
                null
        );

        verify(categoryRepository).findById(1L);
        verify(categoryRepository).save(categoryEntity);

        assertEquals(formatted, categoryEntity.getName());
    }

    @Test
    void renameCategory_shouldThrowNameConflictException_whenNameAlreadyExistsOnUpdate() {
        String validName = "Paris";
        Long existingId =  2L;

        categoryDto.setId(1L);
        categoryDto.setName(validName);

        when(nameFormatter.formatName(categoryDto.getName())).thenReturn(categoryDto.getName());
        when(categoryRepository.findIdByName(categoryDto.getName())).thenReturn(existingId);
        doThrow(
                new NameConflictException(
                        NameConflictType.CATEGORY_UPDATE,
                        "Name already exists",
                        categoryDto.getId()
                )
        ).when(nameValidation).validateUniqueNameOnUpdate(
                eq(NameConflictType.CATEGORY_UPDATE),
                eq(categoryDto.getName()),
                eq(categoryDto.getId()),
                eq(existingId)
        );

        NameConflictException exc = assertThrows(NameConflictException.class, () -> categoryService.renameCategory(categoryDto));

        assertEquals(NameConflictType.CATEGORY_UPDATE,exc.getNameConflictType());
        assertEquals(categoryDto.getId(),exc.getEntityId());

        verify(nameValidation).validateUniqueNameOnUpdate(
                NameConflictType.CATEGORY_UPDATE,
                categoryDto.getName(),
                categoryDto.getId(),
                existingId
        );

        verify(categoryRepository, never()).save(any());
    }


    @Test
    void updateCategory_shouldThrowEntityNotFoundException_whenCategoryDoesNotExist() {
        categoryDto.setId(1L);
        when(nameFormatter.formatName(anyString())).thenReturn(formattedName);
        when(categoryRepository.findIdByName(formattedName)).thenReturn(null);

        doNothing().when(nameValidation).validateUniqueNameOnUpdate(any(),any(),any(),any());

        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class,()->categoryService.renameCategory(categoryDto));
        verify(categoryRepository,never()).save(any());

    }

    /// DELETE
    @Test
    void deleteCategory_shouldDeleteSuccessfully() {
        when(categoryRepository.findById(categoryEntity.getId())).thenReturn(Optional.of(categoryEntity));
        when(tourRepository.existsByCategory_Id(categoryEntity.getId())).thenReturn(false);

        categoryService.deleteCategoryById(categoryEntity.getId());

        verify(categoryRepository).deleteById(categoryEntity.getId());
    }


    @Test
    void deleteCategory_shouldThrowEntityNotFoundException_whenCategoryDoesNotExist() {
        when(categoryRepository.findById(categoryEntity.getId())).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class,()->categoryService.deleteCategoryById(categoryEntity.getId()));

        verify(categoryRepository,never()).deleteById(categoryEntity.getId());
    }

    @Test
    void deleteCategory_shouldThrowEntityDeleteConflict_whenCategoryExistsInTour() {
        when(categoryRepository.findById(categoryEntity.getId())).thenReturn(Optional.of(categoryEntity));
        when(tourRepository.existsByCategory_Id(categoryEntity.getId())).thenReturn(true);

        assertThrows(EntityDeleteConflictException.class,()->categoryService.deleteCategoryById(categoryEntity.getId()));

        verify(categoryRepository,never()).deleteById(categoryEntity.getId());
    }
}