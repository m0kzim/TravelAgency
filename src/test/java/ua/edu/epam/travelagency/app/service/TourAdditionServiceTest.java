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
import ua.edu.epam.travelagency.app.tour.model.dto.TourAdditionDto;
import ua.edu.epam.travelagency.app.tour.model.entity.TourAddition;
import ua.edu.epam.travelagency.app.tour.model.mapper.TourAdditionMapper;
import ua.edu.epam.travelagency.app.tour.repository.TourAdditionRepository;
import ua.edu.epam.travelagency.app.tour.repository.TourRepository;
import ua.edu.epam.travelagency.app.tour.service.TourAdditionService;
import ua.edu.epam.travelagency.app.tour.service.util.NameFormatter;
import ua.edu.epam.travelagency.app.tour.service.util.NameValidation;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TourAdditionServiceTest {

    private TourAdditionDto dto;
    private TourAddition addition;
    private final String invalidName = "  tEsT  ";
    private final String formattedName = "Test";

    @Mock
    private TourAdditionRepository additionRepository;

    @Mock
    private TourAdditionMapper additionMapper;

    @Mock
    private TourRepository tourRepository;

    @Mock
    private NameValidation nameValidation;

    @Mock
    private NameFormatter nameFormatter;

    @InjectMocks
    private TourAdditionService tourAdditionService;

    @BeforeEach
    void setUp() {
        dto = TourAdditionDto.builder().name(invalidName).build();
        addition = TourAddition.builder().id(1L).name(formattedName).build();
    }

    /// CREATE
    @Test
    void create_shouldCreateNewTourAddition() {
        when(nameFormatter.formatName(dto.getName())).thenReturn(formattedName);
        when(additionRepository.existsByName(formattedName)).thenReturn(false);
        when(additionMapper.toEntity(dto)).thenReturn(addition);
        when(additionRepository.save(any())).thenReturn(addition);

        tourAdditionService.createNewAddition(dto);

        assertEquals(formattedName, addition.getName());
        verify(additionRepository).save(addition);
    }

    @Test
    void create_shouldThrowNameConflictException() {
        when(nameFormatter.formatName(dto.getName())).thenReturn(formattedName);
        when(additionRepository.existsByName(formattedName)).thenReturn(true);

        doThrow(new NameConflictException(
                NameConflictType.ADDITION_CREATE,
                "Addition already exists",
                dto.getId()
                )

        ).when(nameValidation).validateUniqueNameOnCreate(
                eq(NameConflictType.ADDITION_CREATE),
                eq(formattedName),
                eq(dto.getId()),
                eq(true)
        );

        NameConflictException exc = assertThrows(NameConflictException.class, () -> tourAdditionService.createNewAddition(dto));
        assertEquals(NameConflictType.ADDITION_CREATE, exc.getNameConflictType());

        verify(additionRepository,never()).save(any());
    }

    /// RENAME
    @Test
    void update_shouldUpdateExistingTourAddition() {
        dto.setId(1L);

        when(nameFormatter.formatName(dto.getName())).thenReturn(formattedName);
        when(additionRepository.findById(dto.getId())).thenReturn(Optional.of(addition));

        when(additionRepository.save(any())).thenReturn(addition);

        tourAdditionService.renameAddition(dto);

        assertEquals(formattedName, addition.getName());
        assertEquals(dto.getId(), addition.getId());

        verify(additionRepository).save(addition);

    }

    @Test
    void update_shouldThrowNameConflictException() {
        dto.setId(1L);

        when(nameFormatter.formatName(dto.getName())).thenReturn(formattedName);
        when(additionRepository.findIdByName(formattedName)).thenReturn(1L);
        doThrow(new NameConflictException(
                NameConflictType.ADDITION_UPDATE,
                "Addition already exists",
                dto.getId()
        )).when(nameValidation).validateUniqueNameOnUpdate(
                NameConflictType.ADDITION_UPDATE,
                formattedName,
                dto.getId(),
                1L
        );

        NameConflictException exc = assertThrows(NameConflictException.class, () -> tourAdditionService.renameAddition(dto));
        assertEquals(NameConflictType.ADDITION_UPDATE, exc.getNameConflictType());

        verify(additionRepository,never()).save(any());
    }

    @Test
    void update_shouldThrowEntityNotFoundException() {
        dto.setId(1L);

        when(nameFormatter.formatName(dto.getName())).thenReturn(formattedName);
        when(additionRepository.findById(dto.getId())).thenThrow(
                new EntityNotFoundException("No found addition with id: " + dto.getId())
        );

        assertThrows(EntityNotFoundException.class, () -> tourAdditionService.renameAddition(dto));

        verify(additionRepository,never()).save(any());
    }

    /// DELETE
    @Test
    void delete_shouldDeleteTourAddition() {
        dto.setId(1L);

        when(additionRepository.findById(dto.getId())).thenReturn(Optional.of(addition));
        when(tourRepository.existsByTourAdditions_Id(dto.getId())).thenReturn(false);

        tourAdditionService.deleteAddition(dto);

        assertEquals(dto.getId(), addition.getId());
        verify(additionRepository).deleteById(addition.getId());
    }

    @Test
    void delete_shouldThrowEntityNotFoundException() {
        dto.setId(1L);

        when(additionRepository.findById(dto.getId())).thenReturn(Optional.of(addition));
        when(additionRepository.findById(dto.getId())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> tourAdditionService.deleteAddition(dto));

        verify(additionRepository,never()).deleteById(addition.getId());

    }

    @Test
    void delete_shouldThrowEntityDeleteConflictException() {
        dto.setId(1L);

        when(additionRepository.findById(dto.getId())).thenReturn(Optional.of(addition));
        when(tourRepository.existsByTourAdditions_Id(dto.getId())).thenReturn(true);
        assertThrows(EntityDeleteConflictException.class, () -> tourAdditionService.deleteAddition(dto));

        verify(additionRepository,never()).deleteById(addition.getId());
    }

}