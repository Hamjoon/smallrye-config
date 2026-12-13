package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_28_SBDTest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple ConfigSource with a map of properties
        Map<String, String> props = new HashMap<>();
        props.put("my.map.one", "1");
        props.put("my.map.two", "2");
        // a property that does not belong to the map prefix
        props.put("other.prop", "ignore");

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
                return 275;
            }

            @Override
            public java.util.Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(testSource)   // fixed method name
                .build();

        // 1️⃣ Existing map prefix – should return a populated Optional<Map>
        Optional<Map<String, Integer>> present = config.getOptionalValues("my.map", String.class, Integer.class);
        assertTrue("Optional should be present for existing prefix", present.isPresent());

        Map<String, Integer> map = present.get();
        assertEquals("Map should contain exactly two entries", 2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // 2️⃣ Non‑existent prefix – should return an empty Optional
        Optional<Map<String, Integer>> absent = config.getOptionalValues("missing.prefix", String.class, Integer.class);
        assertFalse("Optional should be empty for missing prefix", absent.isPresent());
    }
}
