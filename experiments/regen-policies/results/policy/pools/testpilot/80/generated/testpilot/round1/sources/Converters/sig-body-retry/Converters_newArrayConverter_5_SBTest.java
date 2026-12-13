package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newArrayConverter(Converter, Class)}.
 */
public class Converters_newArrayConverter_5_SBTest {

    @Test
    public void testNewArrayConverter() {
        // --------------------------------------------------------------------
        // 1. Verify that a proper array type returns a non‑null Converter.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> itemConverter = (Converter<String>) Mockito.mock(Converter.class);
        // The mock does not need to be used for this part of the test; we only
        // need a valid Converter instance to pass to the method under test.
        Converter<String[]> arrayConverter = Converters.newArrayConverter(itemConverter, String[].class);
        assertNotNull("Converter for a valid array type must not be null", arrayConverter);

        // --------------------------------------------------------------------
        // 2. Verify that a non‑array type causes an IllegalArgumentException
        //    with the expected message from ConfigMessages.
        // --------------------------------------------------------------------
        try {
            Converters.newArrayConverter(itemConverter, String.class);
            fail("Expected IllegalArgumentException when a non‑array type is supplied");
        } catch (IllegalArgumentException e) {
            // The message should contain the name of the offending type.
            String expectedFragment = String.class.getName();
            assertThat("Exception message should mention the non‑array type",
                    e.getMessage(), Matchers.containsString(expectedFragment));
        }
    }
}
