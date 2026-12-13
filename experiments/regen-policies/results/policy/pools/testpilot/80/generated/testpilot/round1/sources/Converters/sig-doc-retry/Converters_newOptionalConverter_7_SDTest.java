package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_newOptionalConverter_7_SDTest {

    @Test
    public void testNewOptionalConverter() {
        // 1. Delegate that returns a non‑null value
        Converter<String> nonNullDelegate = input -> "converted:" + input;
        Converter<Optional<String>> optionalConverter = Converters.newOptionalConverter(nonNullDelegate);
        Optional<String> result = optionalConverter.convert("test");
        assertTrue("Result should be present when delegate returns non‑null", result.isPresent());
        assertEquals("converted:test", result.get());

        // 2. Delegate that returns null
        Converter<String> nullDelegate = input -> null;
        Converter<Optional<String>> optionalConverterFromNull = Converters.newOptionalConverter(nullDelegate);
        Optional<String> nullResult = optionalConverterFromNull.convert("anything");
        assertFalse("Result should be empty when delegate returns null", nullResult.isPresent());

        // 3. Null delegate should cause NPE
        try {
            Converters.newOptionalConverter(null);
            fail("Expected NullPointerException when delegate converter is null");
        } catch (NullPointerException e) {
            // expected – optionally verify the message if ConfigMessages defines one
            // e.g., assertEquals(ConfigMessages.msg.delegateConverterMustNotBeNull(), e.getMessage());
        }
    }
}
