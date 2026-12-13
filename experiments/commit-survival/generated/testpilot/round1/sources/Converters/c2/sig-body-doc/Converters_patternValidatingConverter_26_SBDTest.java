package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.regex.Pattern;

public class Converters_patternValidatingConverter_26_SBDTest {

    @Test
    public void testPatternValidatingConverter() {
        // ----- arrange -------------------------------------------------------
        // a mock delegate that simply returns the supplied string when it matches
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn("123");

        // pattern that accepts exactly three digits
        Pattern pattern = Pattern.compile("\\d{3}");

        // the validator we are testing
        Converter<String> validator = Converters.patternValidatingConverter(delegate, pattern);

        // ----- act & assert: matching value ----------------------------------
        String ok = validator.convert("123");
        assertEquals("123", ok);
        Mockito.verify(delegate).convert("123");

        // ----- act & assert: non‑matching value ------------------------------
        try {
            validator.convert("abc");
            fail("Expected IllegalArgumentException for value not matching the pattern");
        } catch (IllegalArgumentException e) {
            // the message should be the one produced by ConfigMessages
            String expectedMsg = ConfigMessages.msg.invalidPattern("abc", pattern).getMessage();
            assertEquals(expectedMsg, e.getMessage());
        }

        // delegate must not be invoked for the failing case
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
