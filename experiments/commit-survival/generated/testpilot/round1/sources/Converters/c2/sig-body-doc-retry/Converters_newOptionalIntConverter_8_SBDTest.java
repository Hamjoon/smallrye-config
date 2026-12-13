package io.smallrye.config;

import java.util.OptionalInt;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.eclipse.microprofile.config.spi.Converter;

/**
 * Tests for {@link Converters#newOptionalIntConverter(Converter)}.
 */
public class Converters_newOptionalIntConverter_8_SBDTest {

    @Test
    public void testNewOptionalIntConverter() {
        // ----- normal delegate behaviour -----
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("42")).thenReturn(42);
        Mockito.when(delegate.convert("none")).thenReturn(null);

        // Create the OptionalInt converter
        Converter<OptionalInt> optConverter = Converters.newOptionalIntConverter(delegate);
        assertNotNull("The returned converter must not be null", optConverter);

        // 1) delegate returns a non‑null Integer → OptionalInt is present
        OptionalInt present = optConverter.convert("42");
        assertTrue("OptionalInt should be present when delegate returns a value", present.isPresent());
        assertEquals("OptionalInt value must match delegate's Integer", 42, present.getAsInt());

        // 2) delegate returns null → OptionalInt is empty
        OptionalInt empty = optConverter.convert("none");
        assertFalse("OptionalInt should be empty when delegate returns null", empty.isPresent());

        // ----- null delegate handling -----
        try {
            Converters.newOptionalIntConverter(null);
            fail("Expected NullPointerException when delegateConverter is null");
        } catch (NullPointerException e) {
            // The message is defined in ConfigMessages; we only assert that it mentions the argument name.
            assertThat(e.getMessage(), Matchers.containsString("delegateConverter"));
        }
    }
}
