package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;
import java.util.Optional;

/**
 * Tests for {@link SmallRyeConfig#getOptionalValues(String, Class, Class)}.
 */
public class SmallRyeConfig_getOptionalValues_25_SBDTest {

    @Test
    public void testGetOptionalValues() {
        // -----------------------------------------------------------------
        // Prepare a configuration source that contains a map‑like set of
        // properties under the prefix "my.map".
        // -----------------------------------------------------------------
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                props.put("my.map.key1", "value1");
                props.put("my.map.key2", "value2");
            }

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
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // -----------------------------------------------------------------
        // Build the SmallRyeConfig instance with the custom source.
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSources(testSource)
                .build();

        // -----------------------------------------------------------------
        // 1) Verify that a present map is returned for an existing prefix.
        // -----------------------------------------------------------------
        Optional<Map<String, String>> optMap = config.getOptionalValues("my.map", String.class, String.class);
        assertTrue("Optional map should be present for existing prefix", optMap.isPresent());

        Map<String, String> map = optMap.get();
        assertEquals("Map should contain exactly 2 entries", 2, map.size());
        assertEquals("value1", map.get("key1"));
        assertEquals("value2", map.get("key2"));

        // -----------------------------------------------------------------
        // 2) Verify that an empty Optional is returned for a missing prefix.
        // -----------------------------------------------------------------
        Optional<Map<String, String>> missing = config.getOptionalValues("non.existent", String.class, String.class);
        assertFalse("Optional should be empty for a missing prefix", missing.isPresent());
    }
}
