package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.OptionalLong;

public class Converters_newOptionalLongConverter_9_SBDTest {

    @Test
    public void testNewOptionalLongConverter() {
        // ----- normal delegate behaviour -----
        @SuppressWarnings("unchecked")
        Converter<Long> delegate = Mockito.mock(Converter.class);
        // delegate returns a Long value
        Mockito.when(delegate.convert("123")).thenReturn(123L);
        // delegate returns null
        Mockito.when(delegate.convert("null")).thenReturn(null);

        // obtain the OptionalLong converter
        Converter<OptionalLong> optionalLongConverter = Converters.newOptionalLongConverter(delegate);

        // conversion of a non‑null value should yield an OptionalLong containing that value
        OptionalLong resultPresent = optionalLongConverter.convert("123");
        assertTrue("OptionalLong should be present for non‑null delegate result", resultPresent.isPresent());
        assertEquals("OptionalLong value should match delegate Long value", 123L, resultPresent.getAsLong());

        // conversion of a null value should yield an empty OptionalLong
        OptionalLong resultEmpty = optionalLongConverter.convert("null");
        assertFalse("OptionalLong should be empty when delegate returns null", resultEmpty.isPresent());

        // ----- null delegate handling -----
        try {
            Converters.newOptionalLongConverter(null);
            fail("Expected NullPointerException when delegate converter is null");
        } catch (NullPointerException e) {
            // The message should mention the delegate converter; exact wording is implementation‑dependent,
            // so we only assert that it contains a relevant keyword.
            assertThat(e.getMessage(), Matchers.containsString("delegate"));
        }
    }
}
