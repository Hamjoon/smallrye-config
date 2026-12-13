package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Type;
import org.eclipse.microprofile.config.spi.Converter;

/**
 * Tests for {@link Converters#getConverterType(Class)}.
 */
public class Converters_getConverterType_2_STest {

    // A simple valid converter implementation
    public static class StringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // A class that does NOT implement Converter – used to trigger the error path
    public static class NotAConverter {
    }

    @Test
    public void testGetConverterType() {
        // ----- happy path ----------------------------------------------------
        // The method should return the generic type argument of the converter (String.class)
        Type result = Converters.getConverterType(StringConverter.class);
        assertEquals("The converter type should be String.class", String.class, result);

        // ----- error path ----------------------------------------------------
        // Passing a class that does not implement Converter must result in an
        // IllegalArgumentException produced by ConfigMessages.invalidConverterClass(...)
        try {
            Converters.getConverterType(NotAConverter.class);
            fail("Expected IllegalArgumentException for a non‑converter class");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message comes from ConfigMessages
            String expectedMessage = ConfigMessages.msg.invalidConverterClass(NotAConverter.class).getMessage();
            assertThat("Exception message should match ConfigMessages output",
                       e.getMessage(), Matchers.equalTo(expectedMessage));
        }
    }
}
