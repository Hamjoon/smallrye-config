package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newArrayConverter(Converter, Class)}.
 */
public class Converters_newArrayConverter_5_SBTest {

    @Test
    public void testNewArrayConverter() {
        // -------------------------------------------------
        // 1. Successful creation of an array converter for String[]
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> itemConverter = Mockito.mock(Converter.class);
        // The item converter simply returns the same string it receives
        Mockito.when(itemConverter.convert("a")).thenReturn("a");
        Mockito.when(itemConverter.convert("b")).thenReturn("b");
        Mockito.when(itemConverter.convert("c")).thenReturn("c");

        Converter<String[]> arrayConverter = Converters.newArrayConverter(itemConverter, String[].class);
        assertNotNull("Array converter must not be null", arrayConverter);

        // Convert a comma‑separated string into a String[]
        String[] result = arrayConverter.convert("a,b,c");
        assertArrayEquals("Converted array does not match expected values",
                new String[] { "a", "b", "c" }, result);

        // -------------------------------------------------
        // 2. Verify that a non‑array type causes the expected exception
        // -------------------------------------------------
        try {
            Converters.newArrayConverter(itemConverter, String.class);
            fail("Expected an exception because String.class is not an array type");
        } catch (RuntimeException e) {
            // The message should contain the name of the offending type
            assertTrue("Exception message should mention the non‑array type",
                    e.getMessage().contains(String.class.getName()));
        }
    }
}
