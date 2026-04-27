package ua.edu.epam.travelagency.app.page.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ua.edu.epam.travelagency.app.page.model.FaqRequest;
import ua.edu.epam.travelagency.app.page.model.dto.FaqAnswerDTO;
import ua.edu.epam.travelagency.app.page.model.dto.FaqRequestDto;
import ua.edu.epam.travelagency.app.page.model.mapper.FaqRequestMapper;
import ua.edu.epam.travelagency.app.page.model.util.FaqRequestStatus;
import ua.edu.epam.travelagency.app.page.repository.FaqRequestRepository;
import ua.edu.epam.travelagency.app.page.service.util.EmailSender;
import ua.edu.epam.travelagency.app.page.service.util.FaqRequestValidator;
import ua.edu.epam.travelagency.app.user.model.User;
import ua.edu.epam.travelagency.app.user.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class FaqRequestService {

    private final FaqRequestRepository faqRequestRepository;
    private final FaqRequestValidator faqValidator;
    private final FaqRequestMapper mapper;

    private final EmailSender emailSender;
    private final UserRepository userRepository;

    /// GET REQUEST DTO
    public FaqRequestDto getDtoByIdOrThrow(Long id) {
        log.debug("Fetching FAQ request DTO for ID: {}", id);
        FaqRequest result = faqRequestRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("FAQ request with ID {} not found", id);
                    return new EntityNotFoundException();
                });
        return mapper.toDto(result);
    }

    /// GET PENDING REQUESTS
    public List<FaqRequestDto> getPendingRequestDtos() {
        log.debug("Fetching all pending FAQ requests");
        List<FaqRequest> pending = faqRequestRepository.findByStatus(FaqRequestStatus.PENDING);
        return pending.stream()
                .sorted(Comparator.comparing(FaqRequest::getCreatedAt))
                .map(mapper::toDto)
                .toList();
    }


    /// GET COMPLETED REQUESTS
    public List<FaqRequestDto> getCompletedRequestDtos() {
        log.debug("Fetching all completed FAQ requests");
        List<FaqRequest> completed = faqRequestRepository.findByStatus(FaqRequestStatus.COMPLETED);
        return completed.stream()
                .sorted(Comparator.comparing(FaqRequest::getUpdatedAt).reversed())
                .map(mapper::toDto)
                .toList();
    }

    /// ANSWER TO REQUEST
    public void sendAnswerToRequest(FaqAnswerDTO dto) {

        log.info("Processing answer for FAQ request ID: {}", dto.getId());

        FaqRequest request = faqRequestRepository.findById(dto.getId())
                .orElseThrow(() -> {
                    log.error("Failed to answer: Request ID {} not found", dto.getId());
                    return new EntityNotFoundException("Request with id " + dto.getId() + " not found");
                });

        faqValidator.isNoAnswered(mapper.toDto(request));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User admin = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> {
                    log.error("Security error: Admin user '{}' not found in database", authentication.getName());
                    return new EntityNotFoundException("Admin user not found");
                });

        String answeredBy = admin.getFirstName() + " " + admin.getLastName();

        log.debug("Sending email answer to: {}", request.getEmail());
        emailSender.sendAnswerEmail(request.getEmail(), request.getQuestion(), dto.getAnswer(), answeredBy);

        dto.setAnsweredBy(answeredBy);
        request.setStatus(FaqRequestStatus.COMPLETED);
        request.setAnswer(dto.getAnswer());
        request.setUpdatedAt(LocalDateTime.now());
        request.setAnsweredBy(admin);

        faqRequestRepository.save(request);
        log.info("FAQ request ID: {} successfully answered by Admin: {}", dto.getId(), answeredBy);
    }

    /// DELETE COMPLETED REQUEST
    public void deleteFaqRequest(FaqRequestDto dto) {
        log.info("Attempting to delete FAQ request ID: {}", dto.getId());
        faqValidator.isDeleteAcceptable(dto);

        FaqRequest request = faqRequestRepository.findById(dto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Request with id " + dto.getId() + " not found"));

        faqRequestRepository.delete(request);
        log.info("FAQ request ID: {} deleted successfully", dto.getId());
    }

    /// DELETE ALL COMPLETED REQUEST
    public void deleteAllCompletedRequest() {
        log.warn("ADMIN ACTION: Deleting all completed FAQ requests");
        List<FaqRequest> completed = faqRequestRepository.findByStatus(FaqRequestStatus.COMPLETED);
        int count = completed.size();

        faqRequestRepository.deleteAll(completed);
        log.info("Successfully deleted {} completed FAQ requests", count);
    }

    /// ANY
    /// SAVE FAQ REQUEST
    public void saveFaqRequest(FaqRequestDto dto) {
        log.info("New FAQ request received from email: {}", dto.getEmail());
        FaqRequest faqRequest = FaqRequest.builder()
                .email(dto.getEmail())
                .question(dto.getQuestion())
                .build();

        FaqRequest savedRequest = faqRequestRepository.save(faqRequest);
        log.info("New FAQ request saved with ID: {}", savedRequest.getId());
    }
}
