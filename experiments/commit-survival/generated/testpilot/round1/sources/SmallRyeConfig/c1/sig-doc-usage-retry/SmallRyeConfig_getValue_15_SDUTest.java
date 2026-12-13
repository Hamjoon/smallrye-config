package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSource;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;   // <-- fixed import
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_15_SDUTest {

    @Test
    public void testGetValue() {
        // Prepare a simple in‑memory config source
        Map<String, String> props = new HashMap<>();
        props.put("app.port", "8080");
        props.put("app.enabled", "true");
        props.put("app.name", "SmallRye");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSource(props, 100))
                .build();

        // 1. Verify conversion to Integer
        Integer port = config.getValue("app.port", Converters.INTEGER);
        assertEquals(Integer.valueOf(8080), port);

        // 2. Verify conversion to Boolean
        Boolean enabled = config.getValue("app.enabled", Converters.BOOLEAN);
        assertTrue(enabled);

        // 3. Verify conversion to String (no conversion needed, but we can use the identity converter)
        String name = config.getValue("app.name", Converters.STRING);
        assertEquals("SmallRye", name);

        // 4. Verify that a missing property results in NoSuchElementException
        try {
            config.getValue("app.missing", Converters.INTEGER);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected exception
        }

        // 5. Verify a custom converter (e.g., converting a comma‑separated list to an array)
        props.put("app.numbers", "1,2,3");
        // Re‑build config to include the new property
        config = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSource(props, 100))
                .build();

        Converter<int[]> csvIntArrayConverter = new Converter<int[]>() {
            @Override
            public int[] convert(String value) {
                String[] parts = value.split(",");
                int[] result = new int[parts.length];
                for (int i = 0; i < parts.length; i++) {
                    result[i] = Integer.parseInt(parts[i].trim());
                }
                return result;
            }
        };

        int[] numbers = config.getValue("app.numbers", csvIntArrayConverter);
        assertArrayEquals(new int[]{1, 2, 3}, numbers);
    }
}
