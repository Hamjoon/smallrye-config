package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_9_SBTest {

    @Test
    public void testGetValues() {
        // ----- 1. Prepare a ConfigSource that only contains map entries (no direct map property) -----
        Map<String, String> props = new HashMap<>();
        props.put("my.map.key1", "10");
        props.put("my.map.key2", "20");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // ----- 2. Build the SmallRyeConfig instance with the above source -----
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // ----- 3. Define converters and a map factory -----
        Converter<String> keyConverter = s -> s.toUpperCase();          // key: "key1" -> "KEY1"
        Converter<Integer> valueConverter = Integer::valueOf;          // value: "10" -> 10
        IntFunction<Map<String, Integer>> mapFactory = size -> new HashMap<>(size);

        // ----- 4. Invoke getValues and verify the result -----
        Map<String, Integer> result = config.getValues("my.map", keyConverter, valueConverter, mapFactory);

        assertEquals("The map should contain exactly two entries", 2, result.size());
        assertTrue("Result should contain key KEY1", result.containsKey("KEY1"));
        assertTrue("Result should contain key KEY2", result.containsKey("KEY2"));
        assertEquals(Integer.valueOf(10), result.get("KEY1"));
        assertEquals(Integer.valueOf(20), result.get("KEY2"));
    }
}
