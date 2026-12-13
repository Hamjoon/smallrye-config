package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#minimumValueConverter(Converter, Comparable, boolean)}.
 */
public class Converters_minimumValueConverter_14_SBDTest {

    @Test
    public void testMinimumValueConverter() {
        // ----- Setup a mock delegate converter -----
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        // The delegate simply parses the string as an Integer
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("6")).thenReturn(6);
        Mockito.when(delegate.convert("4")).thenReturn(4);

        // ----- Inclusive minimum (value equal to minimum is allowed) -----
        Converter<Integer> inclusiveConverter = Converters.minimumValueConverter(delegate, 5, true);
        // value equal to the minimum
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // value greater than the minimum
        assertEquals(Integer.valueOf(6), inclusiveConverter.convert("6"));
        // verify delegate was invoked
        Mockito.verify(delegate).convert("5");
        Mockito.verify(delegate).convert("6");

        // ----- Exclusive minimum (value equal to minimum is NOT allowed) -----
        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(delegate, 5, false);
        // value greater than the minimum should succeed
        assertEquals(Integer.valueOf(6), exclusiveConverter.convert("6"));
        // value equal to the minimum must cause an exception
        try {
            exclusiveConverter.convert("5");
            fail("Expected an IllegalArgumentException because the value equals the exclusive minimum");
        } catch (IllegalArgumentException e) {
            // The message should come from ConfigMessages; we only check that it is not null
            assertNotNull(e.getMessage());
        }

        // ----- Value below the minimum must also fail (both inclusive and exclusive) -----
        try {
            inclusiveConverter.convert("4");
            fail("Expected an IllegalArgumentException because the value is below the inclusive minimum");
        } catch (IllegalArgumentException e) {
            assertNotNull(e.getMessage());
        }

        try {
            exclusiveConverter.convert("4");
            fail("Expected an IllegalArgumentException because the value is below the exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertNotNull(e.getMessage());
        }

        // Verify that the delegate was called for the "4" case as well
        Mockito.verify(delegate).convert("4");
    }
}
