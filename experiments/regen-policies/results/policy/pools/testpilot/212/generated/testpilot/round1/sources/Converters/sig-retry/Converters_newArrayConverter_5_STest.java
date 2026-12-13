package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_newArrayConverter_5_STest {

    @Test
    public void testNewArrayConverter() {
        // ----- Test with primitive int[] -----
        // Item converter that turns a String into an Integer
        Converter<Integer> intItemConverter = Integer::valueOf;

        // Create an array converter for int[]
        Converter<int[]> intArrayConverter = Converters.newArrayConverter(intItemConverter, int[].class);

        // Convert a comma‑separated string (including spaces) into an int[]
        int[] intResult = intArrayConverter.convert("10, 20,30");
        assertArrayEquals(new int[] {10, 20, 30}, intResult);

        // ----- Test with object String[] -----
        // Item converter that returns the string unchanged (identity)
        Converter<String> stringItemConverter = s -> s;

        // Create an array converter for String[]
        Converter<String[]> stringArrayConverter = Converters.newArrayConverter(stringItemConverter, String[].class);

        // Convert a comma‑separated string into a String[]
        String[] stringResult = stringArrayConverter.convert("alpha, beta,gamma");
        assertArrayEquals(new String[] {"alpha", "beta", "gamma"}, stringResult);
    }
}
