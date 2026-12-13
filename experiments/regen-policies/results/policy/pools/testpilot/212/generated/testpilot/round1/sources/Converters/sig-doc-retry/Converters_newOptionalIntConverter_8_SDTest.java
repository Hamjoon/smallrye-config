package io.smallrye.config;

import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.OptionalInt;

/**
 * Tests for {@link Converters#newOptionalIntConverter(Converter)}.
 */
public class Converters_newOptionalIntConverter_8_SDTest {

    @Test
    public void testNewOptionalIntConverter() {
        // 1. Verify that a null delegate causes a NullPointerException.
        try {
            Converters.newOptionalIntConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException e) {
            // The exact message is not important for the test – just ensure the exception is thrown.
            assertNotNull("Exception message should not be null", e.getMessage());
        }

        // 2. Create a mock delegate converter.
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123);
        Mockito.when(delegate.convert("null")).thenReturn(null);

        // 3. Obtain the OptionalInt‑wrapping converter.
        Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(delegate);

        // 4. When the delegate returns a non‑null Integer, the wrapper should return a present OptionalInt.
        OptionalInt present = optionalIntConverter.convert("123");
        assertTrue("OptionalInt should be present", present.isPresent());
        assertEquals("OptionalInt value should match delegate result", 123, present.getAsInt());

        // 5. When the delegate returns null, the wrapper should return OptionalInt.empty().
        OptionalInt empty = optionalIntConverter.convert("null");
        assertFalse("OptionalInt should be empty when delegate returns null", empty.isPresent());

        // 6. Verify that the delegate was invoked with the expected arguments.
        Mockito.verify(delegate).convert("123");
        Mockito.verify(delegate).convert("null");
    }
}
