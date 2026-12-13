package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newArrayConverter(Converter, Class)}.
 */
public class Converters_newArrayConverter_5_SBDTest {

    @Test
    public void testNewArrayConverter() {
        // --------------------------------------------------------------------
        // 1. Verify that a non‑array type causes the expected exception.
        // --------------------------------------------------------------------
        Converter<String> dummyItemConverter = Mockito.mock(Converter.class);
        try {
            Converters.newArrayConverter(dummyItemConverter, Integer.class);
            fail("Expected an IllegalArgumentException because Integer.class is not an array type");
        } catch (IllegalArgumentException e) {
            // The message is produced by ConfigMessages.msg.notArrayType(...)
            assertThat(e.getMessage(), Matchers.containsString("not an array type"));
        }

        // --------------------------------------------------------------------
        // 2. Verify successful conversion for a valid array type.
        // --------------------------------------------------------------------
        // Mock an item converter that simply returns the trimmed string it receives.
        Converter<String> itemConverter = Mockito.mock(Converter.class);
        Mockito.when(itemConverter.convert("a")).thenReturn("a");
        Mockito.when(itemConverter.convert("b")).thenReturn("b");
        Mockito.when(itemConverter.convert("c")).thenReturn("c");

        // Create an array converter for String[].
        Converter<String[]> arrayConverter = Converters.newArrayConverter(itemConverter, String[].class);

        // Convert a comma‑separated string.
        String[] result = arrayConverter.convert("a,b,c");

        // Verify the resulting array content.
        assertArrayEquals(new String[] { "a", "b", "c" }, result);

        // Verify that the item converter was invoked for each element.
        Mockito.verify(itemConverter).convert("a");
        Mockito.verify(itemConverter).convert("b");
        Mockito.verify(itemConverter).convert("c");
        Mockito.verifyNoMoreInteractions(itemConverter);
    }
}
