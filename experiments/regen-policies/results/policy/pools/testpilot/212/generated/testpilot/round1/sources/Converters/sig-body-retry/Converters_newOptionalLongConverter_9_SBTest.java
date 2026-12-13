package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.OptionalLong;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalLongConverter(Converter)}.
 */
public class Converters_newOptionalLongConverter_9_SBTest {

    @Test
    public void testNewOptionalLongConverter() {
        // Arrange: create a mock delegate converter for Long values
        @SuppressWarnings("unchecked")
        Converter<Long> delegate = (Converter<Long>) Mockito.mock(Converter.class);

        // Define behaviour for a normal value
        Mockito.when(delegate.convert("123")).thenReturn(123L);
        // Define behaviour for a null value (simulating an empty optional)
        Mockito.when(delegate.convert("null")).thenReturn(null);

        // Act: obtain the OptionalLong converter
        Converter<OptionalLong> optionalLongConverter = Converters.newOptionalLongConverter(delegate);

        // 1. Normal conversion – should wrap the Long into OptionalLong
        OptionalLong result = optionalLongConverter.convert("123");
        assertTrue("Result should be present for non‑null delegate value", result.isPresent());
        assertEquals("Wrapped value must match delegate conversion", 123L, result.getAsLong());

        // Verify delegate was called exactly once with the expected argument
        Mockito.verify(delegate, Mockito.times(1)).convert("123");

        // 2. Null conversion – should produce an empty OptionalLong
        OptionalLong emptyResult = optionalLongConverter.convert("null");
        assertFalse("Result should be empty when delegate returns null", emptyResult.isPresent());

        // Verify delegate was called for the second argument as well
        Mockito.verify(delegate, Mockito.times(1)).convert("null");

        // 3. Exception propagation – delegate throws, converter must re‑throw
        RuntimeException failure = new RuntimeException("delegate failure");
        Mockito.when(delegate.convert("boom")).thenThrow(failure);
        try {
            optionalLongConverter.convert("boom");
            fail("Expected exception to be propagated from delegate");
        } catch (RuntimeException e) {
            assertSame("Exception should be the same instance thrown by delegate", failure, e);
        }

        // Ensure the delegate was invoked for the exceptional case
        Mockito.verify(delegate, Mockito.times(1)).convert("boom");
    }
}
