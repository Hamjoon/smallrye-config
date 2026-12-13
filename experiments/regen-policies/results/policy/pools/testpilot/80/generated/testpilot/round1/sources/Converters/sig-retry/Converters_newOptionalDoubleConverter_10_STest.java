package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.OptionalDouble;

public class Converters_newOptionalDoubleConverter_10_STest {

    @Test
    public void testNewOptionalDoubleConverter() {
        // Arrange: mock a delegate Converter<Double>
        @SuppressWarnings("unchecked")
        Converter<Double> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("1.23")).thenReturn(1.23);
        Mockito.when(delegate.convert("empty")).thenReturn(null);

        // Act: create the OptionalDouble converter
        Converter<OptionalDouble> optionalConverter = Converters.newOptionalDoubleConverter(delegate);

        // Assert: value is present and correct
        OptionalDouble present = optionalConverter.convert("1.23");
        assertTrue("OptionalDouble should be present", present.isPresent());
        assertEquals("Converted value should match", 1.23, present.getAsDouble(), 0.000001);

        // Assert: null from delegate yields empty OptionalDouble
        OptionalDouble empty = optionalConverter.convert("empty");
        assertFalse("OptionalDouble should be empty", empty.isPresent());

        // Verify delegate was called with the exact arguments
        Mockito.verify(delegate).convert("1.23");
        Mockito.verify(delegate).convert("empty");

        // Verify exception propagation
        RuntimeException boom = new RuntimeException("boom");
        Mockito.when(delegate.convert("bad")).thenThrow(boom);
        try {
            optionalConverter.convert("bad");
            fail("Expected RuntimeException to be propagated");
        } catch (RuntimeException e) {
            assertSame("Exception should be propagated unchanged", boom, e);
        }
    }
}
