package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.Converter; // Fixed import: use the correct package
import java.util.OptionalInt;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalIntConverter(Converter)}.
 */
public class Converters_newOptionalIntConverter_8_SBDTest {

    @Test
    public void testNewOptionalIntConverter() {
        // -----------------------------------------------------------------
        // 1. Verify that a null delegate causes a NullPointerException with the
        //    expected message.
        // -----------------------------------------------------------------
        try {
            Converters.newOptionalIntConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException e) {
            assertEquals(ConfigMessages.msgConverterIsNull(), e.getMessage());
        }

        // -----------------------------------------------------------------
        // 2. Create a mock delegate converter and stub its behaviour.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("42")).thenReturn(42);
        Mockito.when(delegate.convert("null")).thenReturn(null);

        // -----------------------------------------------------------------
        // 3. Obtain the OptionalInt converter and verify it is not null.
        // -----------------------------------------------------------------
        Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(delegate);
        assertNotNull("The OptionalInt converter must not be null", optionalIntConverter);

        // -----------------------------------------------------------------
        // 4. When the delegate returns a non‑null Integer, the result must be
        //    an OptionalInt containing that value.
        // -----------------------------------------------------------------
        OptionalInt present = optionalIntConverter.convert("42");
        assertTrue("OptionalInt should be present for non‑null delegate result", present.isPresent());
        assertEquals("OptionalInt value must match delegate's Integer", 42, present.getAsInt());

        // -----------------------------------------------------------------
        // 5. When the delegate returns null, the result must be OptionalInt.empty().
        // -----------------------------------------------------------------
        OptionalInt empty = optionalIntConverter.convert("null");
        assertFalse("OptionalInt should be empty when delegate returns null", empty.isPresent());
    }
}
