package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.OptionalDouble;

public class Converters_newOptionalDoubleConverter_10_SDTest {

    @Test
    public void testNewOptionalDoubleConverter() {
        // ----- normal conversion (delegate returns a non‑null Double) -----
        @SuppressWarnings("unchecked")
        Converter<Double> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn(2.5);

        Converter<OptionalDouble> optConverter = Converters.newOptionalDoubleConverter(delegate);
        OptionalDouble result = optConverter.convert("value");

        assertTrue("OptionalDouble should be present when delegate returns a Double", result.isPresent());
        assertEquals("OptionalDouble value should match delegate's Double", 2.5, result.getAsDouble(), 0.000001);

        // ----- delegate returns null (should map to OptionalDouble.empty()) -----
        Mockito.when(delegate.convert("null")).thenReturn(null);
        OptionalDouble nullResult = optConverter.convert("null");
        assertFalse("OptionalDouble should be empty when delegate returns null", nullResult.isPresent());

        // ----- passing a null delegate must throw NPE -----
        try {
            Converters.newOptionalDoubleConverter(null);
            fail("Expected NullPointerException when delegateConverter is null");
        } catch (NullPointerException e) {
            // The exact message is implementation‑specific; we only assert that it mentions the argument.
            assertThat(e.getMessage(), Matchers.containsString("delegateConverter"));
        }
    }
}
