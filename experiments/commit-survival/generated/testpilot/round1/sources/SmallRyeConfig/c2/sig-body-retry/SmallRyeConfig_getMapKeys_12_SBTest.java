package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getMapKeys_12_SBTest {

    /**
     * Very small {@link ConfigSource} implementation that simply wraps a {@link Map}.
     */
    private static final class SimpleMapConfigSource implements ConfigSource {
        private final Map<String, String> properties;
        private final String name;

        SimpleMapConfigSource(Map<String, String> properties, String name) {
            this.properties = Collections.unmodifiableMap(new HashMap<>(properties));
            this.name = name;
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            // Default ordinal for user‑provided sources
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

    @Test
    public void testGetMapKeys() {
        // Prepare a set of properties
        Map<String, String> props = new HashMap<>();
        props.put("my.prop.one", "1");
        props.put("my.prop.two", "2");
        props.put("my.prop", "base");
        props.put("other.prop", "x");
        props.put("my.prop.nested.inner", "deep");

        // Build a SmallRyeConfig instance that only contains the above map source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new SimpleMapConfigSource(props, "test-source"))
                .build();

        // 1. Query with a non‑empty prefix
        Map<String, String> result = config.getMapKeys("my.prop");
        // Expected keys: "one", "two", "nested.inner"
        assertEquals("Unexpected number of entries for prefix 'my.prop'", 3, result.size());
        assertEquals("my.prop.one", result.get("one"));
        assertEquals("my.prop.two", result.get("two"));
        assertEquals("my.prop.nested.inner", result.get("nested.inner"));
        // The exact property "my.prop" must NOT be present because it is not a map entry
        assertFalse("Base property should not be returned as a map key", result.containsKey(""));

        // 2. Query with an empty prefix – should return all top‑level property names
        Map<String, String> all = config.getMapKeys("");
        assertEquals("Unexpected number of entries for empty prefix", props.size(), all.size());
        for (Map.Entry<String, String> e : props.entrySet()) {
            assertEquals("Mapping for key '" + e.getKey() + "' is incorrect", e.getKey(), all.get(e.getKey()));
        }
    }
}
