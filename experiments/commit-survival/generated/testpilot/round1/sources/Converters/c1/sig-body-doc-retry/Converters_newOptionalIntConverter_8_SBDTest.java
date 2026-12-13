package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.OptionalInt;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalIntConverter(Converter)}.
 */
public class Converters_newOptionalIntConverter_8_SBDTest {

    @Test
    public void testNewOptionalIntConverter() {
        // ----- happy path: delegate returns a non‑null Integer -----
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("42")).thenReturn(42);

        Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(delegate);
        assertNotNull("Converter must not be null", optionalIntConverter);

        OptionalInt result = optionalIntConverter.convert("42");
        assertNotNull("Result must not be null", result);
        assertTrue("OptionalInt should be present", result.isPresent());
        assertEquals("OptionalInt value must match delegate value", 42, result.getAsInt());

        // ----- edge case: delegate returns null -> OptionalInt.empty() -----
        @SuppressWarnings("unchecked")
        Converter<Integer> nullReturningDelegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(nullReturningDelegate.convert("null")).thenReturn(null);

        Converter<OptionalInt> nullResultConverter = Converters.newOptionalIntConverter(nullReturningDelegate);
        OptionalInt nullResult = nullResultConverter.convert("null");
        assertNotNull("Result must not be null", nullResult);
        assertFalse("OptionalInt should be empty when delegate returns null", nullResult.isPresent());

        // ----- illegal argument: delegate is null -----
        try {
            Converters.newOptionalIntConverter(null);
            fail("Expected NullPointerException when delegateConverter is null");
        } catch (NullPointerException e) {
            // The message is provided by ConfigMessages.nullArgument, but we only assert that an NPE is thrown.
            assertThat(e.getMessage(), notNullValue());
        }

        // Verify that the delegate converters were called exactly once with the expected arguments
        Mockito.verify(delegate, Mockito.times(1)).convert("42");
        Mockito.verify(nullReturningDelegate, Mockito.times(1)).convert("null");
        Mockito.verifyNoMoreInteractions(delegate, nullReturningDelegate);
    }
}
