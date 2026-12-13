package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.regex.PatternSyntaxException;

public class Converters_patternValidatingConverter_27_SDTest {

    @Test
    public void testPatternValidatingConverter() {
        // ----- 1. Set up a delegate converter that simply returns the supplied value -----
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("abc")).thenReturn("abc");
        Mockito.when(delegate.convert("abc123")).thenReturn("abc123");

        // ----- 2. Create a validator with a valid regex pattern -----
        Converter<String> validator = Converters.patternValidatingConverter(delegate, "^[a-z]+$");

        // ----- 3. Verify that a matching value is accepted and delegated correctly -----
        assertEquals("abc", validator.convert("abc"));

        // ----- 4. Verify that a non‑matching value causes an IllegalArgumentException -----
        try {
            validator.convert("abc123");
            fail("Expected IllegalArgumentException because the value does not match the pattern");
        } catch (IllegalArgumentException e) {
            // The message should contain the offending pattern (implementation detail)
            assertThat(e.getMessage(), Matchers.containsString("^[a-z]+$"));
        }

        // ----- 5. Verify that an invalid regex pattern causes PatternSyntaxException at creation time -----
        try {
            Converters.patternValidatingConverter(delegate, "[");
            fail("Expected PatternSyntaxException because the pattern syntax is invalid");
        } catch (PatternSyntaxException e) {
            // Expected exception – test passes
        }
    }
}
