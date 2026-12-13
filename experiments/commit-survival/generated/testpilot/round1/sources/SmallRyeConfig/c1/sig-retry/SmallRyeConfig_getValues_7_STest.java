package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_7_STest {

    @Test
    public void testGetValues() {
        // Prepare an in‑memory ConfigSource with map‑style properties
        Map<String, String> props = new HashMap<>();
        props.put("my.map.key1", "10");
        props.put("my.map.key2", "20");
        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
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

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(source)   // corrected method name
                .build();

        // Retrieve the map using getValues
        Map<String, Integer> result = config.getValues("my.map", String.class, Integer.class);

        // Verify the map content and type conversion
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(Integer.valueOf(10), result.get("key1"));
        assertEquals(Integer.valueOf(20), result.get("key2"));
    }
}
