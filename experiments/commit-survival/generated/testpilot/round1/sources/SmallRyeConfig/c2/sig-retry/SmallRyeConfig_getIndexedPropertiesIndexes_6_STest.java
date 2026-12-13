package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getIndexedPropertiesIndexes_6_STest {

    @Test
    public void testGetIndexedPropertiesIndexes() {
        // Prepare a ConfigSource with indexed and non‑indexed properties
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0].value", "zero");
        props.put("my.prop[1].value", "one");
        props.put("my.prop[2].value", "two");
        props.put("other.prop", "plain");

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

            // New method required by the ConfigSource interface
            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Verify that the indexes for the indexed property are correctly detected
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        assertEquals("Expected three indexes for 'my.prop'", List.of(0, 1, 2), indexes);

        // Verify that a non‑indexed property yields an empty list
        List<Integer> empty = config.getIndexedPropertiesIndexes("other.prop");
        assertTrue("Expected no indexes for a non‑indexed property", empty.isEmpty());
    }
}
