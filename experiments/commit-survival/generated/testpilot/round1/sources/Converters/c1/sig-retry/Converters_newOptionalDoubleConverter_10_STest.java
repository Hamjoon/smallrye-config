package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.OptionalDouble;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalDoubleConverter(Converter)}.
 */
public class Converters_newOptionalDoubleConverter_10_STest {

    @Test
    public void testNewOptionalDoubleConverter() {
        // Arrange – create a mock delegate converter for Double
        @SuppressWarnings("unchecked")
        Converter<Double> delegate = Mockito.mock(Converter.class);

        // Define behaviour for a valid double string
        Mockito.when(delegate.convert("1.23")).thenReturn(1.23d);
        // Define behaviour for a null‑producing conversion
        Mockito.when(delegate.convert("null")).thenReturn(null);

        // Act – obtain the OptionalDouble converter
        Converter<OptionalDouble> optionalConverter = Converters.newOptionalDoubleConverter(delegate);

        // Assert – when the delegate returns a Double, we get an OptionalDouble with that value
        OptionalDouble present = optionalConverter.convert("1.23");
        assertTrue("OptionalDouble should be present", present.isPresent());
        assertThat(present.getAsDouble(), closeTo(1.23d, 0.000001d));

        // Assert – when the delegate returns null, we get an empty OptionalDouble
        OptionalDouble empty = optionalConverter.convert("null");
        assertFalse("OptionalDouble should be empty", empty.isPresent());

        // Verify that the delegate was called exactly as expected
        Mockito.verify(delegate).convert("1.23");
        Mockito.verify(delegate).convert("null");
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
