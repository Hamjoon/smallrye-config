package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConverterOrNull_42_SBTest {

    // a simple class for which no converter is registered
    static class NoConverter {}

    @Test
    public void testGetConverterOrNull() {
        // Build a config with the default sources and converters
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .build();

        // 1. Exact converter for a boxed type (Integer)
        Converter<Integer> intConv = config.getConverterOrNull(Integer.class);
        assertNotNull("Converter for Integer should not be null", intConv);
        assertEquals("Converter should parse string to integer", Integer.valueOf(123), intConv.convert("123"));

        // 2. Primitive type conversion (int) – should delegate to boxed type converter
        Converter<Integer> primIntConv = config.getConverterOrNull(int.class);
        assertNotNull("Converter for primitive int should not be null", primIntConv);
        assertEquals("Primitive int converter should behave like Integer converter", Integer.valueOf(456), primIntConv.convert("456"));

        // 3. Array conversion (int[]) – should produce an array converter based on the component type
        Converter<int[]> intArrayConv = config.getConverterOrNull(int[].class);
        assertNotNull("Converter for int[] should not be null", intArrayConv);
        int[] resultArray = intArrayConv.convert("1,2,3");
        assertArrayEquals("Array converter should split and convert each element", new int[]{1, 2, 3}, resultArray);

        // 4. A type with no registered converter should return null
        Converter<NoConverter> noConv = config.getConverterOrNull(NoConverter.class);
        assertNull("Converter for an unknown type should be null", noConv);
    }
}
