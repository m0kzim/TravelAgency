package ua.edu.epam.travelagency.app.page.service.util;

import org.springframework.stereotype.Component;
import ua.edu.epam.travelagency.app.page.exception.FaqRequestException;
import ua.edu.epam.travelagency.app.page.model.dto.FaqRequestDto;
import ua.edu.epam.travelagency.app.page.model.util.FaqRequestStatus;

@Component
public class FaqRequestValidator {

    public void isDeleteAcceptable(FaqRequestDto faqRequestDto){
        if(faqRequestDto.getStatus() == FaqRequestStatus.PENDING){
            throw new FaqRequestException(
                    "Can not delete request with status " + faqRequestDto.getStatus());
        }
    }

    public void isNoAnswered(FaqRequestDto dto) {
        if(dto.getStatus() == FaqRequestStatus.COMPLETED){
            throw new FaqRequestException("This request already completed and can not be it twice " + dto.getStatus());
        }
    }
}
