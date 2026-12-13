package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- corrected import
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_28_SDTest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple ConfigSource with a few prefixed properties
        Map<String, String> props = new HashMap<>();
        props.put("my.prefix.key1", "10");
        props.put("my.prefix.key2", "20");
        props.put("other.prefix.key", "99"); // should be ignored

        ConfigSource testSource = new ConfigSource() {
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

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // 1. Existing prefix – should return a populated Optional<Map<String,Integer>>
        Optional<Map<String, Integer>> optMap = config.getOptionalValues("my.prefix", String.class, Integer.class);
        assertTrue("Optional should be present for existing prefix", optMap.isPresent());

        Map<String, Integer> map = optMap.get();
        assertEquals("Map should contain exactly 2 entries", 2, map.size());
        assertEquals(Integer.valueOf(10), map.get("key1"));
        assertEquals(Integer.valueOf(20), map.get("key2"));
        assertFalse("Map should not contain unrelated keys", map.containsKey("key"));

        // 2. Non‑existing prefix – should return Optional.empty()
        Optional<Map<String, Integer>> empty = config.getOptionalValues("non.existing", String.class, Integer.class);
        assertFalse("Optional should be empty for a missing prefix", empty.isPresent());
    }
}
