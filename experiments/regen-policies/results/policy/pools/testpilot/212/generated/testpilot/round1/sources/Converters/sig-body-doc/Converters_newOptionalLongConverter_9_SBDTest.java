package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import java.util.OptionalLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Converters_newOptionalLongConverter_9_SBDTest {

    @Test
    public void testNewOptionalLongConverter() {
        // ----- happy path – delegate returns a non‑null Long -----
        @SuppressWarnings("unchecked")
        Converter<Long> delegate = (Converter<Long>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123L);

        Converter<OptionalLong> optionalConverter = Converters.newOptionalLongConverter(delegate);
        assertNotNull("The returned converter must not be null", optionalConverter);

        OptionalLong present = optionalConverter.convert("123");
        assertTrue("OptionalLong should be present when delegate returns a value", present.isPresent());
        assertEquals("OptionalLong value must match delegate value", 123L, present.getAsLong());

        // ----- happy path – delegate returns null -----
        Mockito.when(delegate.convert("null")).thenReturn(null);
        OptionalLong empty = optionalConverter.convert("null");
        assertFalse("OptionalLong must be empty when delegate returns null", empty.isPresent());

        // ----- null delegate must cause NPE with the correct message -----
        try {
            Converters.newOptionalLongConverter(null);
            fail("Expected NullPointerException when delegate converter is null");
        } catch (NullPointerException e) {
            String expectedMessage = ConfigMessages.msgConverterIsNull();
            assertThat("Exception message should contain the config message",
                    e.getMessage(), Matchers.containsString(expectedMessage));
        }
    }
}
