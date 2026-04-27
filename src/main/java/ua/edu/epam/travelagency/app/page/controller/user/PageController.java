package ua.edu.epam.travelagency.app.page.controller.user;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ua.edu.epam.travelagency.app.page.model.dto.FaqRequestDto;

@Controller
@PreAuthorize("permitAll()")
public class PageController {

    @GetMapping("/about-us")
    public String aboutUs() {
        return "common/page/about-us";
    }

    @GetMapping("/faq")
    public String faq(Model model) {
        model.addAttribute("request", new FaqRequestDto());
        return "common/page/faq";
    }

    @GetMapping("contact")
    public String contact() {
        return "common/page/contact";
    }
}
