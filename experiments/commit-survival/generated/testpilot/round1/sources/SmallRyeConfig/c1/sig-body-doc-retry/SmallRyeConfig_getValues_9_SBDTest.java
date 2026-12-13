package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_9_SBDTest {

    @Test
    public void testGetValues() {
        // -----------------------------------------------------------------
        // Prepare a ConfigSource containing a map expressed as sub‑properties
        // -----------------------------------------------------------------
        Map<String, String> raw = new HashMap<>();
        raw.put("my.map.key1", "val1");
        raw.put("my.map.key2", "val2");

        ConfigSource source = new ConfigSource() {
            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                return raw;
            }

            @Override
            public String getValue(String name) {
                return raw.get(name);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public Set<String> getPropertyNames() {
                return raw.keySet();
            }
        };

        // ---------------------------------------------------------------
        // Build the SmallRyeConfig instance using the above ConfigSource
        // ---------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // ---------------------------------------------------------------
        // Invoke getValues – we ask for a LinkedHashMap to verify the
        // supplied mapFactory is honoured (order preservation)
        // ---------------------------------------------------------------
        IntFunction<Map<String, String>> mapFactory = LinkedHashMap::new;
        Map<String, String> result = config.getValues(
                "my.map",
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                mapFactory);

        // ---------------------------------------------------------------
        // Assertions
        // ---------------------------------------------------------------
        // The result must be a LinkedHashMap (the factory we passed)
        assertTrue("Result map should be a LinkedHashMap", result instanceof LinkedHashMap);

        // It must contain exactly the two expected entries
        assertThat(result, allOf(
                hasEntry("key1", "val1"),
                hasEntry("key2", "val2")
        ));
        assertEquals("Map size should be 2", 2, result.size());

        // Order must be the same as insertion order in the source map
        // (HashMap does not guarantee order, but we inserted key1 then key2)
        // LinkedHashMap preserves iteration order, so we check the first key.
        String firstKey = result.keySet().iterator().next();
        assertEquals("First key should be 'key1' preserving insertion order", "key1", firstKey);
    }
}
