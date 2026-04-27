package ua.edu.epam.travelagency.app.tour.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ua.edu.epam.travelagency.app.tour.exception.EntityDeleteConflictException;
import ua.edu.epam.travelagency.app.tour.exception.type.DeleteConflictType;
import ua.edu.epam.travelagency.app.tour.exception.type.NameConflictType;
import ua.edu.epam.travelagency.app.tour.model.dto.TourAdditionDto;
import ua.edu.epam.travelagency.app.tour.model.entity.TourAddition;
import ua.edu.epam.travelagency.app.tour.model.mapper.TourAdditionMapper;
import ua.edu.epam.travelagency.app.tour.repository.TourAdditionRepository;
import ua.edu.epam.travelagency.app.tour.repository.TourRepository;
import ua.edu.epam.travelagency.app.tour.service.util.NameFormatter;
import ua.edu.epam.travelagency.app.tour.service.util.NameValidation;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TourAdditionService {

    private final TourAdditionRepository additionRepository;
    private final TourAdditionMapper additionMapper;
    private final TourRepository tourRepository;
    private final NameValidation nameValidation;
    private final NameFormatter nameFormatter;

    public List<TourAdditionDto> getAdditionDtos() {
        return additionRepository.findAll()
                .stream().map(additionMapper::toDto).toList();
    }

    public void createNewAddition(TourAdditionDto dto) {
        String formattedName = nameFormatter.formatName(dto.getName());
        log.info("Attempting to create new tour addition: '{}'", formattedName);

        boolean isExist = additionRepository.existsByName(formattedName);

        nameValidation.validateUniqueNameOnCreate(
                NameConflictType.ADDITION_CREATE,
                formattedName,
                dto.getId(),
                isExist
        );

        dto.setName(formattedName);
        TourAddition saved = additionRepository.save(additionMapper.toEntity(dto));
        log.info("Tour addition '{}' successfully created with ID: {}", saved.getName(), saved.getId());
    }

    public TourAdditionDto getDtoByIdOrThrow(Long id) {
        log.debug("Finding tour addition by ID: {}", id);
        return additionRepository.findById(id).map(additionMapper::toDto).orElseThrow(
                () -> {
                    log.error("Tour addition with ID {} not found", id);
                    return new EntityNotFoundException("No found addition with id : " + id);
                }
        );
    }

    public String renameAddition(TourAdditionDto dto) {
        String formattedName = nameFormatter.formatName(dto.getName());
        log.info("Request to rename addition ID: {} to '{}'", dto.getId(), formattedName);

        Long existingId = additionRepository.findIdByName(formattedName);

        nameValidation.validateUniqueNameOnUpdate(
                NameConflictType.ADDITION_UPDATE,
                formattedName,
                dto.getId(),
                existingId
        );

        TourAddition tourAddition = additionRepository.findById(dto.getId()).orElseThrow(
                () -> {
                    log.error("Rename failed: Addition ID {} not found", dto.getId());
                    return new EntityNotFoundException("No found addition with id : " + dto.getId());
                }
        );

        String oldName = tourAddition.getName();
        tourAddition.setName(formattedName);
        additionRepository.save(tourAddition);

        log.info("Addition ID: {} renamed from '{}' to '{}'", dto.getId(), oldName, formattedName);
        return tourAddition.getName();
    }

    public void deleteAddition(TourAdditionDto toDelete) {
        log.warn("Request to delete tour addition ID: {}", toDelete.getId());

        TourAddition addition = additionRepository.findById(toDelete.getId()).orElseThrow(
                () -> {
                    log.error("Delete failed: Addition ID {} not found", toDelete.getId());
                    return new EntityNotFoundException("No found addition with id : " + toDelete.getId());
                }
        );

        if (tourRepository.existsByTourAdditions_Id(addition.getId())) {
            log.error("Conflict: Addition '{}' (ID: {}) is currently used in active tours", addition.getName(), addition.getId());
            throw new EntityDeleteConflictException(
                    DeleteConflictType.DELETE_ADDITION,
                    toDelete.getId());
        }

        additionRepository.deleteById(addition.getId());
        log.info("Tour addition ID: {} successfully deleted", toDelete.getId());
    }
}
