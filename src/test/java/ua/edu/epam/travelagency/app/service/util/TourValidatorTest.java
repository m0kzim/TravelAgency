package ua.edu.epam.travelagency.app.service.util;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.edu.epam.travelagency.app.tour.exception.TourDataException;
import ua.edu.epam.travelagency.app.tour.exception.type.TourErrorType;
import ua.edu.epam.travelagency.app.tour.model.dto.TourDto;
import ua.edu.epam.travelagency.app.tour.service.util.TourValidator;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

class TourValidatorTest {

    private final TourValidator tourValidator = new TourValidator();
    private TourDto tourDto;

    private void assertValidationException(TourDto tourDto,Long id, TourErrorType expectedError) {
        TourDataException exc = Assertions.assertThrows(TourDataException.class, () -> {
            tourValidator.validateTour(tourDto, id);
        });
        Assertions.assertEquals(expectedError, exc.getErrorType());
    }

    @BeforeEach
    void setUp() {
        tourDto = TourDto.builder()
                .countryId(1L)
                .cityId(1L)
                .categoryId(1L)
                .additionIds(List.of(1L, 2L, 3L))
                .pricePerPerson(BigDecimal.valueOf(101))
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(10))
                .title("Test_Tour")
                .description("Test_Tour_Desc").build();
    }


    @Test
    void validateTour_OnCreate_ShouldThrowException_WhenCountryIdIsNull() {
        tourDto.setCountryId(null);
        assertValidationException(tourDto,tourDto.getId(),TourErrorType.CREATE_COUNTRY_NOT_SELECTED);
    }

    @Test
    void validateTour_OnCreate_ShouldThrowException_WhenCityIdIsNull() {
        tourDto.setCityId(null);

        assertValidationException(tourDto,tourDto.getId(),TourErrorType.CREATE_CITY_NOT_SELECTED);
    }

    @Test
    void validateTour_OnCreate_ShouldThrowException_WhenInvalidDates() {
        tourDto.setEndDate(LocalDate.now().minusDays(11));

        assertValidationException(tourDto,tourDto.getId(),TourErrorType.CREATE_INVALID_DATES);
    }

    @Test
    void validateTour_OnCreate_ShouldThrowException_WhenIllegalDuration() {
        tourDto.setStartDate(LocalDate.now().plusDays(1));
        tourDto.setEndDate(LocalDate.now().plusDays(2));

        assertValidationException(tourDto,tourDto.getId(),TourErrorType.CREATE_ILLEGAL_DURATION);
    }

    @Test
    void validateTour_OnUpdate_ShouldThrowException_WhenCountryIdIsNull() {
        tourDto.setId(1L);
        tourDto.setCountryId(null);

       assertValidationException(tourDto,tourDto.getId(),TourErrorType.UPDATE_COUNTRY_NOT_SELECTED);
    }

    @Test
    void validateTour_OnUpdate_ShouldThrowException_WhenCityIdIsNull() {
        tourDto.setId(1L);
        tourDto.setCityId(null);

       assertValidationException(tourDto,tourDto.getId(),TourErrorType.UPDATE_CITY_NOT_SELECTED);
    }

    @Test
    void validateTour_OnUpdate_ShouldThrowException_WhenInvalidDates() {
        tourDto.setId(1L);
        tourDto.setEndDate(LocalDate.now().minusDays(11));

       assertValidationException(tourDto,tourDto.getId(),TourErrorType.UPDATE_INVALID_DATES);
    }

    @Test
    void validateTour_OnUpdate_ShouldThrowException_WhenIllegalDuration() {
        tourDto.setId(1L);
        tourDto.setStartDate(LocalDate.now().plusDays(1));
        tourDto.setEndDate(LocalDate.now().plusDays(2));

       assertValidationException(tourDto,tourDto.getId(),TourErrorType.UPDATE_ILLEGAL_DURATION);
    }


    @Test
    void validateTour_ShouldPass_WhenDataIsValid() {
        Assertions.assertDoesNotThrow(()->tourValidator.validateTour(tourDto,null));
    }

    @Test
    void validateTour_ShouldPass_WhenDurationIsMin() {
        int minDuration = 0;
        try{
        Field field = TourValidator.class.getDeclaredField("MIN_DURATION");
        field.setAccessible(true);
        minDuration = (int) field.get(tourValidator);
        }catch(NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
        
        tourDto.setEndDate(LocalDate.now().plusDays(minDuration + 1));
        Assertions.assertDoesNotThrow(() -> {
            tourValidator.validateTour(tourDto,null);
        });
    }

    @Test
    void validateTour_ShouldPass_WhenDurationIsMax() {
        int maxDuration = 0;
        try{
            Field field = TourValidator.class.getDeclaredField("MAX_DURATION");
            field.setAccessible(true);
            maxDuration = (int) field.get(tourValidator);
        }catch(NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }

        tourDto.setEndDate(LocalDate.now().plusDays(maxDuration + 1));
        Assertions.assertDoesNotThrow(() -> {
            tourValidator.validateTour(tourDto,null);
        });
        System.out.println(tourDto.getTourDuration());
    }

}