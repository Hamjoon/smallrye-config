package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_getIndexedProperties_6_SBTest {

    @Test
    public void testGetIndexedProperties() {
        // Prepare a map that contains indexed properties
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0]", "first");
        props.put("my.prop[1]", "second");
        props.put("my.prop[2]", "third");
        props.put("unrelated", "value");

        // Create a simple ConfigSource backed by the map
        ConfigSource mapSource = new ConfigSource() {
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
                return "map-source";
            }

            @Override
            public int getOrdinal() {
                // High enough to win over default sources
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Required by ConfigSource interface
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)
                .build();

        // Verify that the indexed properties are returned in the correct order
        List<String> indexed = config.getIndexedProperties("my.prop");
        assertThat(indexed, Matchers.contains("first", "second", "third"));

        // Verify that a non‑existent property yields an empty list
        List<String> empty = config.getIndexedProperties("non.existent");
        assertTrue(empty.isEmpty());
    }
}
