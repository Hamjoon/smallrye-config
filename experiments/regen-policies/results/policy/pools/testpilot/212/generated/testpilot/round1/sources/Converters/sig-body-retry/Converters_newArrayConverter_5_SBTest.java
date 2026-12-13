package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class Converters_newArrayConverter_5_SBTest {

    @Test
    public void testNewArrayConverter() {
        // ----- happy path: array type -----
        // mock an item converter that upper‑cases the input string
        @SuppressWarnings("unchecked")
        Converter<String> itemConverter = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(itemConverter.convert("a")).thenReturn("A");
        Mockito.when(itemConverter.convert("b")).thenReturn("B");
        Mockito.when(itemConverter.convert("c")).thenReturn("C");

        // create the array converter for String[]
        Converter<String[]> arrayConverter = Converters.newArrayConverter(itemConverter, String[].class);

        // convert a comma‑separated string
        String[] result = arrayConverter.convert("a,b,c");

        // verify the conversion result
        assertArrayEquals(new String[] { "A", "B", "C" }, result);

        // verify that the item converter was invoked for each element
        Mockito.verify(itemConverter).convert("a");
        Mockito.verify(itemConverter).convert("b");
        Mockito.verify(itemConverter).convert("c");

        // ----- error path: non‑array type -----
        try {
            Converters.newArrayConverter(itemConverter, Integer.class);
            fail("Expected an exception for non‑array type");
        } catch (IllegalArgumentException e) {
            // the message should contain the name of the offending type
            assertThat(e.getMessage(), containsString(Integer.class.getName()));
        }
    }
}
