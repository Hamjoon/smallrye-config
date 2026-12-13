package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#minimumValueStringConverter(Converter, String, boolean)}.
 */
public class Converters_minimumValueStringConverter_16_SBTest {

    @Test
    public void testMinimumValueStringConverter() {
        // ----- Arrange -------------------------------------------------------
        // Mock a simple Integer converter
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);

        // The delegate must be able to convert the strings we will use
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("15")).thenReturn(15);
        Mockito.when(delegate.convert("9")).thenReturn(9);
        Mockito.when(delegate.convert("8")).thenReturn(8);

        // ----- Act -----------------------------------------------------------
        // Inclusive minimum (value >= 10 is allowed)
        Converter<Integer> inclusiveConverter = Converters.minimumValueStringConverter(delegate, "10", true);
        // Exclusive minimum (value > 10 is allowed)
        Converter<Integer> exclusiveConverter = Converters.minimumValueStringConverter(delegate, "10", false);

        // Verify that the delegate was asked to convert the minimum value during creation
        Mockito.verify(delegate).convert("10");

        // ----- Assert ---------------------------------------------------------
        // Inclusive: values equal to or above the minimum are accepted
        assertEquals(Integer.valueOf(15), inclusiveConverter.convert("15"));
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // Inclusive: a value below the minimum must cause an exception
        try {
            inclusiveConverter.convert("9");
            fail("Expected an IllegalArgumentException for value below inclusive minimum");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException);
            // Optional: check that the message mentions the minimum value
            assertTrue(e.getMessage().contains("minimum"));
        }

        // Exclusive: values strictly above the minimum are accepted
        assertEquals(Integer.valueOf(15), exclusiveConverter.convert("15"));
        // Exclusive: the exact minimum must be rejected
        try {
            exclusiveConverter.convert("10");
            fail("Expected an IllegalArgumentException for value equal to exclusive minimum");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException);
            assertTrue(e.getMessage().contains("minimum"));
        }

        // Exclusive: a value below the minimum must also be rejected
        try {
            exclusiveConverter.convert("9");
            fail("Expected an IllegalArgumentException for value below exclusive minimum");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException);
        }
    }
}
