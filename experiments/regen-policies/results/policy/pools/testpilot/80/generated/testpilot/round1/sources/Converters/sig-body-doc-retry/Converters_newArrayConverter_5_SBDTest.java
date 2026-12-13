package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Converters_newArrayConverter_5_SBDTest {

    @Test
    public void testNewArrayConverter() {
        // -----------------------------------------------------------------
        // 1. Verify that a non‑array type causes the expected IllegalArgumentException
        // -----------------------------------------------------------------
        try {
            // Use a mock Converter just to satisfy the method signature
            Converter<Object> dummy = Mockito.mock(Converter.class);
            Converters.newArrayConverter(dummy, String.class); // String.class is not an array type
            fail("Expected IllegalArgumentException because the supplied type is not an array");
        } catch (IllegalArgumentException e) {
            // The message should contain the class name we passed in
            assertThat(e.getMessage(), Matchers.containsString("java.lang.String"));
        }

        // -----------------------------------------------------------------
        // 2. Verify successful conversion of a comma‑separated String into an array
        // -----------------------------------------------------------------
        // Simple item converter that turns a String into an Integer
        Converter<Integer> intItemConverter = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value.trim());
            }
        };

        // Obtain the array converter for Integer[]
        Converter<Integer[]> arrayConverter = Converters.newArrayConverter(intItemConverter, Integer[].class);

        // Perform the conversion
        Integer[] result = arrayConverter.convert("10, 20,30");

        // Validate the result
        assertNotNull("Resulting array must not be null", result);
        assertEquals("Array length must match number of items", 3, result.length);
        assertArrayEquals("Array contents must be correctly converted",
                new Integer[] { 10, 20, 30 }, result);
    }
}
