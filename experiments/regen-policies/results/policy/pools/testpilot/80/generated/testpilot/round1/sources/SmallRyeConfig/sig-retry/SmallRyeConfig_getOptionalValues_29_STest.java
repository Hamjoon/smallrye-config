package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_29_STest {

    @Test
    public void testGetOptionalValues() {
        // -----------------------------------------------------------------
        // 1. Build a SmallRyeConfig with a simple Map‑based ConfigSource.
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        // map entries: my.map.key1[0]=v1, my.map.key1[1]=v2, my.map.key2[0]=v3
        props.put("my.map.key1[0]", "v1");
        props.put("my.map.key1[1]", "v2");
        props.put("my.map.key2[0]", "v3");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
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
                // high ordinal to make sure it wins over defaults
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // -----------------------------------------------------------------
        // 2. Invoke getOptionalValues for an existing map property.
        // -----------------------------------------------------------------
        IntFunction<ArrayList<String>> factory = ArrayList::new;
        Optional<Map<String, ArrayList<String>>> opt = config.getOptionalValues(
                "my.map", String.class, String.class, factory);

        assertTrue("Optional should be present for existing map entries", opt.isPresent());

        Map<String, ArrayList<String>> resultMap = opt.get();
        // Expect two keys: key1 and key2
        assertEquals("Map should contain exactly 2 keys", 2, resultMap.size());

        // Verify values for key1
        ArrayList<String> key1Values = resultMap.get("key1");
        assertNotNull("Values for key1 must not be null", key1Values);
        assertEquals("key1 should have 2 values", 2, key1Values.size());
        assertEquals("First value for key1", "v1", key1Values.get(0));
        assertEquals("Second value for key1", "v2", key1Values.get(1));

        // Verify values for key2
        ArrayList<String> key2Values = resultMap.get("key2");
        assertNotNull("Values for key2 must not be null", key2Values);
        assertEquals("key2 should have 1 value", 1, key2Values.size());
        assertEquals("Only value for key2", "v3", key2Values.get(0));

        // -----------------------------------------------------------------
        // 3. Invoke getOptionalValues for a non‑existent map property.
        // -----------------------------------------------------------------
        Optional<Map<String, ArrayList<String>>> missing = config.getOptionalValues(
                "non.existing", String.class, String.class, factory);
        assertFalse("Optional should be empty for a missing property", missing.isPresent());
    }
}
