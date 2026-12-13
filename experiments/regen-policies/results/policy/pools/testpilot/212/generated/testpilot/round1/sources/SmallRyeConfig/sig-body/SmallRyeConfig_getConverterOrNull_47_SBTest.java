package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.UUID;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConverterOrNull_47_SBTest {

    @Test
    public void testGetConverterOrNull() {
        // Build a SmallRyeConfig instance with the default sources (no custom configuration needed for conversion tests)
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .build();

        // 1. Exact converter – Integer
        Converter<Integer> intConv = config.getConverterOrNull(Integer.class);
        assertNotNull("Converter for Integer should not be null", intConv);
        assertEquals("Converter should parse string to Integer", Integer.valueOf(42), intConv.convert("42"));

        // 2. Primitive type – int (should delegate to Integer converter)
        Converter<Integer> primIntConv = config.getConverterOrNull(int.class);
        assertNotNull("Converter for primitive int should not be null", primIntConv);
        // The implementation may return the same instance; we only require functional equivalence
        assertEquals("Primitive int converter should behave like Integer converter", Integer.valueOf(7), primIntConv.convert("7"));

        // 3. Array type – int[]
        Converter<int[]> intArrayConv = config.getConverterOrNull(int[].class);
        assertNotNull("Converter for int[] should not be null", intArrayConv);
        int[] expectedArray = new int[]{1, 2, 3};
        int[] actualArray = intArrayConv.convert("1,2,3");
        assertArrayEquals("Array converter should split and convert each element", expectedArray, actualArray);

        // 4. Implicit converter – UUID (has static fromString method)
        Converter<UUID> uuidConv = config.getConverterOrNull(UUID.class);
        assertNotNull("Implicit converter for UUID should not be null", uuidConv);
        String uuidStr = "123e4567-e89b-12d3-a456-426614174000";
        UUID expectedUuid = UUID.fromString(uuidStr);
        assertEquals("UUID converter should produce correct UUID", expectedUuid, uuidConv.convert(uuidStr));

        // 5. No converter – Object (no built‑in or implicit converter)
        Converter<Object> objectConv = config.getConverterOrNull(Object.class);
        assertNull("Converter for Object should be null (no conversion available)", objectConv);
    }
}
