package io.smallrye.config;

import io.smallrye.config.Converter; // corrected import
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalConverter(Converter)}.
 */
public class Converters_newOptionalConverter_7_STest {

    @Test
    public void testNewOptionalConverter() {
        // ----- arrange -----
        // a delegate converter that turns a String into an Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("42")).thenReturn(42);
        // delegate returns null for an empty string (simulating “no value”)
        Mockito.when(delegate.convert("")).thenReturn(null);

        // ----- act -----
        Converter<Optional<Integer>> optionalConverter = Converters.newOptionalConverter(delegate);

        // ----- assert -----
        // normal conversion – should be present
        Optional<Integer> present = optionalConverter.convert("42");
        assertTrue("Optional should be present for a non‑null delegate result", present.isPresent());
        assertEquals(Integer.valueOf(42), present.get());

        // conversion that yields null – should be empty
        Optional<Integer> empty = optionalConverter.convert("");
        assertFalse("Optional should be empty when delegate returns null", empty.isPresent());

        // verify that the delegate was invoked exactly once for each input
        Mockito.verify(delegate, Mockito.times(1)).convert("42");
        Mockito.verify(delegate, Mockito.times(1)).convert("");

        // ----- edge case: null delegate -----
        try {
            Converters.newOptionalConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
