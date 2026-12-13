package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;   // fixed import
import java.util.OptionalInt;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Converters_newOptionalIntConverter_8_SBDTest {

    @Test
    public void testNewOptionalIntConverter() {
        // ----- normal delegate behaviour -----
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("42")).thenReturn(42);
        Mockito.when(delegate.convert("none")).thenReturn(null);

        // create the OptionalInt converter
        Converter<OptionalInt> optConverter = Converters.newOptionalIntConverter(delegate);
        assertNotNull("Converter should not be null", optConverter);

        // case: delegate returns a non‑null Integer
        OptionalInt present = optConverter.convert("42");
        assertTrue("OptionalInt should be present", present.isPresent());
        assertEquals("OptionalInt value should match delegate", 42, present.getAsInt());

        // case: delegate returns null
        OptionalInt empty = optConverter.convert("none");
        assertFalse("OptionalInt should be empty when delegate returns null", empty.isPresent());

        // verify delegate was invoked with the expected arguments
        Mockito.verify(delegate).convert("42");
        Mockito.verify(delegate).convert("none");

        // ----- null delegate handling -----
        try {
            Converters.newOptionalIntConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException e) {
            assertEquals("Exception message should match ConfigMessages",
                    ConfigMessages.msgConverterIsNull(), e.getMessage());
        }
    }
}
