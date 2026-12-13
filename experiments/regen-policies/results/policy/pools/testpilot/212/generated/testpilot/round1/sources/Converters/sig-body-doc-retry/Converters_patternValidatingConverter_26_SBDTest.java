package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.regex.Pattern;

public class Converters_patternValidatingConverter_26_SBDTest {

    @Test
    public void testPatternValidatingConverter() {
        // ----- arrange -----
        // a mock delegate that converts a numeric string to an Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123);

        // pattern that only accepts one or more digits
        Pattern pattern = Pattern.compile("\\d+");

        // the validator returned by the method under test
        Converter<Integer> validator = Converters.patternValidatingConverter(delegate, pattern);

        // ----- act & assert: matching value -----
        int result = validator.convert("123");
        assertEquals(123, result);
        Mockito.verify(delegate).convert("123");

        // ----- act & assert: non‑matching value throws -----
        try {
            validator.convert("abc");
            fail("Expected IllegalArgumentException for value not matching the pattern");
        } catch (IllegalArgumentException e) {
            // the exception message should contain the offending value and the pattern
            assertThat(e.getMessage(), Matchers.containsString("abc"));
            assertThat(e.getMessage(), Matchers.containsString(pattern.pattern()));
        }

        // the delegate must not be invoked for the invalid value
        Mockito.verify(delegate, Mockito.never()).convert("abc");
    }
}
