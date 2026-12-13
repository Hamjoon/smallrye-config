package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_28_SBTest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple ConfigSource that contains a map‑style configuration.
        Map<String, String> props = new HashMap<>();
        props.put("my.map.foo", "10");
        props.put("my.map.bar", "20");
        // a different prefix that does not exist – used to verify the empty case
        props.put("other.prop", "value");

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
                return 100;
            }

            // Required for newer versions of the ConfigSource interface
            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig instance with the above source.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1️⃣ Verify that a map is correctly returned for an existing prefix.
        Optional<Map<String, Integer>> optMap = config.getOptionalValues("my.map", String.class, Integer.class);
        assertTrue("Optional should be present for existing map entries", optMap.isPresent());

        Map<String, Integer> map = optMap.get();
        assertEquals("Map should contain exactly 2 entries", 2, map.size());
        assertEquals("Key 'foo' should map to 10", Integer.valueOf(10), map.get("foo"));
        assertEquals("Key 'bar' should map to 20", Integer.valueOf(20), map.get("bar"));

        // 2️⃣ Verify that an empty Optional is returned when no entries match the prefix.
        Optional<Map<String, Integer>> emptyOpt = config.getOptionalValues("non.existing", String.class, Integer.class);
        assertFalse("Optional should be empty for a non‑existent prefix", emptyOpt.isPresent());
    }
}
