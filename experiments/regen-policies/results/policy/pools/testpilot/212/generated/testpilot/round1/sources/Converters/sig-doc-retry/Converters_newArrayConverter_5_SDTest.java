package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newArrayConverter(Converter, Class)}.
 */
public class Converters_newArrayConverter_5_SDTest {

    @Test
    public void testNewArrayConverter() {
        /* -------------------------------------------------
         *  1. Normal conversion using a real item converter
         * ------------------------------------------------- */
        Converter<Integer> intItemConverter = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };
        Converter<Integer[]> intArrayConverter = Converters.newArrayConverter(intItemConverter, Integer[].class);
        Integer[] intResult = intArrayConverter.convert("10, 20,30");
        assertArrayEquals(new Integer[] { 10, 20, 30 }, intResult);

        /* -------------------------------------------------
         *  2. Conversion using a Mockito mock to verify trimming
         * ------------------------------------------------- */
        @SuppressWarnings("unchecked")
        Converter<String> mockItemConverter = (Converter<String>) Mockito.mock(Converter.class);
        // the mock simply returns the received (already‑trimmed) value
        Mockito.when(mockItemConverter.convert(Mockito.anyString()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        Converter<String[]> stringArrayConverter = Converters.newArrayConverter(mockItemConverter, String[].class);
        String[] stringResult = stringArrayConverter.convert(" a ,b,c ");
        assertArrayEquals(new String[] { "a", "b", "c" }, stringResult);

        // verify that the mock was called with trimmed values only
        Mockito.verify(mockItemConverter).convert("a");
        Mockito.verify(mockItemConverter).convert("b");
        Mockito.verify(mockItemConverter).convert("c");

        /* -------------------------------------------------
         *  3. Null‑argument checks – the method must reject nulls
         * ------------------------------------------------- */
        try {
            Converters.newArrayConverter(null, String[].class);
            fail("Expected NullPointerException when itemConverter is null");
        } catch (NullPointerException expected) {
            // expected
        }

        try {
            Converters.newArrayConverter(mockItemConverter, null);
            fail("Expected NullPointerException when arrayType is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
