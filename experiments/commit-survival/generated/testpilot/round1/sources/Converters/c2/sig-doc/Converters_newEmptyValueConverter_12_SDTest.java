package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newEmptyValueConverter(Converter)}.
 */
public class Converters_newEmptyValueConverter_12_SDTest {

    @Test
    public void testNewEmptyValueConverter() {
        // ----- happy path: delegate is used for non‑empty values -----
        @SuppressWarnings("unchecked")
        Converter<String> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn("converted");

        Converter<String> emptyAware = Converters.newEmptyValueConverter(delegate);
        assertNotNull("The returned converter must not be null", emptyAware);

        // null and empty strings must be treated as empty → result null, delegate not invoked
        assertNull("Converter should return null for null input", emptyAware.convert(null));
        assertNull("Converter should return null for empty string input", emptyAware.convert(""));

        // non‑empty value must be delegated
        assertEquals("Converted value must be returned from delegate", "converted", emptyAware.convert("value"));
        Mockito.verify(delegate, Mockito.times(1)).convert("value");
        Mockito.verifyNoMoreInteractions(delegate);

        // ----- error case: delegate is null -----
        try {
            Converters.newEmptyValueConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException e) {
            // The message is produced by ConfigMessages; we only assert that a NPE is thrown.
            // Optionally, verify the message contains the expected text.
            String expected = ConfigMessages.msg.delegateConverterIsNull();
            assertTrue("Exception message should contain the config message",
                    e.getMessage() == null || e.getMessage().contains(expected));
        }
    }
}
