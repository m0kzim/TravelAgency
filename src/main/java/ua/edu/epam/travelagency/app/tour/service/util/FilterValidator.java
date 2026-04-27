package ua.edu.epam.travelagency.app.tour.service.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import ua.edu.epam.travelagency.app.tour.exception.TourFilterException;
import ua.edu.epam.travelagency.app.tour.exception.type.TourFilterErrorType;
import ua.edu.epam.travelagency.app.tour.model.dto.filter.TourFilterDto;

import java.time.LocalDate;

@Component
public class FilterValidator {

    private static final Logger LOGGER = LoggerFactory.getLogger(FilterValidator.class);

    private void validateFilterDates(TourFilterDto filters) {
        LocalDate today = LocalDate.now();

        if (filters.getStartDate() != null && filters.getStartDate().isBefore(today)) {
            LOGGER.warn("Start date is in the past");
            throw new TourFilterException(TourFilterErrorType.INVALID_DATE_RANGE);
        }

        if (filters.getStartDate() != null && filters.getEndDate() != null
                && filters.getEndDate().isBefore(filters.getStartDate())) {
            LOGGER.warn("End date is before start date");
            throw new TourFilterException(TourFilterErrorType.INVALID_DATE_RANGE);
        }

        LOGGER.debug("Filter dates validation success");
    }

    private void validateFilterPrices(TourFilterDto filters) {
        if (filters.getMinPrice() != null && filters.getMaxPrice() != null
                && filters.getMinPrice().compareTo(filters.getMaxPrice()) >= 0) {
            LOGGER.warn("Filter price range is invalid : {}", FilterValidator.class.getSimpleName());
            throw new TourFilterException(TourFilterErrorType.INVALID_PRICE_RANGE);
        }
        LOGGER.debug("Filter price validation success : {}", FilterValidator.class.getSimpleName());
    }

    public void validateFilters(TourFilterDto filters){
        validateFilterPrices(filters);
        validateFilterDates(filters);
    }
}
