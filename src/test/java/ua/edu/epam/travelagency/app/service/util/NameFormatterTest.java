package ua.edu.epam.travelagency.app.service.util;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ua.edu.epam.travelagency.app.tour.service.util.NameFormatter;


class NameFormatterTest {

    private final NameFormatter nameFormatter = new NameFormatter();


    @Test
    void formatNameShouldReturnFormattedName() {
        String input  = "  TestNAMEIsVALID";
        String expected = "Testnameisvalid";
        String result = nameFormatter.formatName(input);
        Assertions.assertEquals( expected,result);
    }

    @Test
    void formatNameShouldReturnEmptyStringWhenInputIsNull() {
        String input  = null;
        String expected = "";
        String result = nameFormatter.formatName(input);
        Assertions.assertEquals(expected,result);
    }

    @Test
    void formatNameShouldReturnEmptyStringWhenInputIsEmpty() {
        String input  = "    ";
        String expected = "";
        String result = nameFormatter.formatName(input);
        Assertions.assertEquals(expected,result);
    }

    @ParameterizedTest
    @CsvSource({
            "'  lonDON', 'London'",
            "'SANTA-  maria', 'Santa Maria'",
            "'  NEW york', 'New York'"

    })
    void formatLocationShouldReturnFormattedName(String input, String expected) {
        String result = nameFormatter.formatLocation(input);
        Assertions.assertEquals( expected,result);
    }

    @Test
    void formatLocationShouldReturnEmptyStringWhenInputIsEmptyOrNull() {
        Assertions.assertAll(
                () -> Assertions.assertEquals("", nameFormatter.formatLocation("    ")),
                () -> Assertions.assertEquals("", nameFormatter.formatLocation(null))
        );
    }

}