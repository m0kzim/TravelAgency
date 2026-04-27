package ua.edu.epam.travelagency.app.page.controller.user;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.edu.epam.travelagency.app.page.model.dto.FaqRequestDto;
import ua.edu.epam.travelagency.app.page.service.FaqRequestService;

@Slf4j
@Controller
@RequestMapping("/faq")
@PreAuthorize("permitAll()")
@RequiredArgsConstructor
public class FaqController {

    private final FaqRequestService service;

    @PostMapping("/send")
    public String sendFaq(
            @Valid @ModelAttribute(name = "request") FaqRequestDto dto,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ){
        if(bindingResult.hasErrors()){
            log.warn("User submitted an invalid FAQ request from email: {}", dto.getEmail());
            return "common/page/faq";
        }

        log.info("Received new FAQ question from: {}", dto.getEmail());
        service.saveFaqRequest(dto);

        redirectAttributes.addFlashAttribute("faqInfoMsg", "Your question has been sent...");
        return "redirect:/faq";
    }
}
