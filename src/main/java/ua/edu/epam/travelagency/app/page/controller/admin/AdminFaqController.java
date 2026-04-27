package ua.edu.epam.travelagency.app.page.controller.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.edu.epam.travelagency.app.page.model.dto.FaqAnswerDTO;
import ua.edu.epam.travelagency.app.page.model.dto.FaqRequestDto;
import ua.edu.epam.travelagency.app.page.service.FaqRequestService;

import java.util.List;


@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/faq")
@PreAuthorize("hasRole('ADMIN')")
public class AdminFaqController {

    private final FaqRequestService service;

    /// GET LIST OF REQUESTS
    @GetMapping("/list")
    public String faqList(
            Model model
    ) {
        log.debug("Admin accessing FAQ management list");
        List<FaqRequestDto> pendingRequests = service.getPendingRequestDtos();
        List<FaqRequestDto> completedRequests = service.getCompletedRequestDtos();

        model.addAttribute("pending", pendingRequests);
        model.addAttribute("completed", completedRequests);
        return "admin/faq/list";
    }

    /// COMPLETE REQUEST
    @PostMapping("/answer/{id}")
    public String completeFaqRequest(
            @PathVariable Long id,
            @Valid @ModelAttribute FaqAnswerDTO answerDTO,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes

    ) {
        if (bindingResult.hasErrors()) {
            log.warn("Invalid FAQ answer submitted for request ID: {}", id);
            redirectAttributes.addFlashAttribute("requestError", "Answer is invalid");
            return "redirect:/admin/faq/list";
        }

        log.info("Admin is submitting an answer for FAQ request ID: {}", id);
        answerDTO.setId(id);
        service.sendAnswerToRequest(answerDTO);

        redirectAttributes.addFlashAttribute("faqInfo", "Request with id " + id + " has been completed");
        return "redirect:/admin/faq/list";
    }

    /// DELETE COMPLETED REQUEST
    @PostMapping("/delete/{id}")
    public String deleteFaqRequest(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        log.info("Admin requested deletion of FAQ request ID: {}", id);
        FaqRequestDto dto = service.getDtoByIdOrThrow(id);
        service.deleteFaqRequest(dto);
        redirectAttributes.addFlashAttribute("faqInfo", "Request with id " + id + " has been deleted");
        return "redirect:/admin/faq/list";
    }

    /// DELETE ALL COMPLETED REQUEST
    @PostMapping("/clear-completed")
    public String clearCompletedFaqRequest(RedirectAttributes redirectAttributes) {
        log.warn("Admin initiated CLEAR ALL completed FAQ requests");
        service.deleteAllCompletedRequest();
        redirectAttributes.addFlashAttribute("faqInfo", "Completed requests have been cleared");
        return "redirect:/admin/faq/list";
    }
}
