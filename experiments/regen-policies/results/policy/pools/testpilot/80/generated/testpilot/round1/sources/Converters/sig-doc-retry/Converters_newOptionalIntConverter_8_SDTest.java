package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.OptionalInt;

import static org.junit.Assert.*;

public class Converters_newOptionalIntConverter_8_SDTest {

    @Test
    public void testNewOptionalIntConverter() {
        // 1. Verify that a null delegate causes a NullPointerException
        try {
            Converters.newOptionalIntConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException e) {
            // The message is defined in ConfigMessages; we only assert that a NPE is thrown.
            assertNotNull(e.getMessage());
        }

        // 2. Create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);

        // Stub behaviour: a normal value and a null value
        Mockito.when(delegate.convert("123")).thenReturn(123);
        Mockito.when(delegate.convert("empty")).thenReturn(null);

        // 3. Obtain the OptionalInt converter
        Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(delegate);

        // 4. When the delegate returns a non‑null Integer, the result must be present
        OptionalInt present = optionalIntConverter.convert("123");
        assertTrue("OptionalInt should be present for non‑null delegate result", present.isPresent());
        assertEquals("OptionalInt value must match delegate's Integer value", 123, present.getAsInt());

        // 5. When the delegate returns null, the result must be empty
        OptionalInt empty = optionalIntConverter.convert("empty");
        assertFalse("OptionalInt should be empty when delegate returns null", empty.isPresent());

        // 6. Verify that the delegate was called with the exact arguments
        Mockito.verify(delegate).convert("123");
        Mockito.verify(delegate).convert("empty");
    }
}
