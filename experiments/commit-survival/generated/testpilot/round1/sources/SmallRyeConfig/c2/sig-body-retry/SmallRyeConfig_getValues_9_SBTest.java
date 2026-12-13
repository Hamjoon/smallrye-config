package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_9_SBTest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource with map‑style properties
        Map<String, String> props = new HashMap<>();
        props.put("my.map.one", "1");
        props.put("my.map.two", "2");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build the SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Converters for key (String) and value (Integer)
        Converter<String> keyConverter = Converters.STRING;
        Converter<Integer> valueConverter = Converters.INTEGER;

        // Map factory that respects the expected size argument
        IntFunction<Map<String, Integer>> mapFactory = size -> new HashMap<>(size);

        // Invoke the method under test
        Map<String, Integer> result = config.getValues("my.map", keyConverter, valueConverter, mapFactory);

        // Verify the map content
        assertEquals("Map should contain two entries", 2, result.size());
        assertTrue("Map should contain key 'one'", result.containsKey("one"));
        assertTrue("Map should contain key 'two'", result.containsKey("two"));
        assertEquals(Integer.valueOf(1), result.get("one"));
        assertEquals(Integer.valueOf(2), result.get("two"));

        // Verify that a missing prefix results in NoSuchElementException
        try {
            config.getValues("non.existent", keyConverter, valueConverter, mapFactory);
            fail("Expected NoSuchElementException for missing property prefix");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}
