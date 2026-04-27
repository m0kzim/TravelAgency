package ua.edu.epam.travelagency.app.tour.service.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ua.edu.epam.travelagency.app.tour.exception.TourDataException;
import ua.edu.epam.travelagency.app.tour.exception.type.TourErrorType;
import ua.edu.epam.travelagency.app.tour.model.dto.TourDto;

import java.time.LocalDate;

@Slf4j
@Component
public class TourValidator {

    private static final int MIN_DURATION = 3;
    private static final int MAX_DURATION = 365;

    public void validateTour(TourDto dto, Long id) {
        validateCountry(dto, id);
        validateCity(dto, id);
        validateDates(dto, id);
        validateDuration(dto, id);
    }

    private void validateDuration(TourDto dto, Long id) {
        log.info("Validating tour duration");
        Integer duration = dto.getTourDuration();
        if (duration == null || duration < MIN_DURATION || duration > MAX_DURATION) {
            log.error("Invalid tour duration: {}", duration);
            throw new TourDataException(
                    id == null
                            ? TourErrorType.CREATE_ILLEGAL_DURATION
                            : TourErrorType.UPDATE_ILLEGAL_DURATION,
                    dto
            );
        }
        log.info("Validating tour duration was successful");
    }

    private void validateDates(TourDto dto, Long id) {
        log.info("Validating tour dates");
        LocalDate startDate = dto.getStartDate();
        LocalDate endDate = dto.getEndDate();

        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            log.error("Invalid tour dates: start {} is after end {}", startDate, endDate);
            throw new TourDataException(
                    id == null
                            ? TourErrorType.CREATE_INVALID_DATES
                            : TourErrorType.UPDATE_INVALID_DATES,
                    dto
            );
        }
        log.info("Validating tour dates was successful");
    }

    private void validateCity(TourDto dto, Long id) {
        log.info("Validating if tour selected a city");
        if (dto.getCityId() == null) {
            log.error("Invalid: tour doesn't have a city selected");
            throw new TourDataException(
                    id == null
                            ? TourErrorType.CREATE_CITY_NOT_SELECTED
                            : TourErrorType.UPDATE_CITY_NOT_SELECTED,
                    dto
            );
        }
        log.info("Validating was successful, tour selected city ID: {}", dto.getCityId());
    }

    private void validateCountry(TourDto dto, Long id) {
        log.info("Validating if tour selected a country");
        if (dto.getCountryId() == null) {
            log.error("Invalid: tour doesn't have a country selected");
            throw new TourDataException(
                    id == null
                            ? TourErrorType.CREATE_COUNTRY_NOT_SELECTED
                            : TourErrorType.UPDATE_COUNTRY_NOT_SELECTED,
                    dto
            );
        }
        log.info("Validating was successful, tour selected country ID: {}", dto.getCountryId());
    }
}