package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_getIndexedProperties_6_STest {

    @Test
    public void testGetIndexedProperties() {
        // Prepare a ConfigSource that contains indexed properties
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0]", "alpha");
        props.put("my.prop[1]", "beta");
        props.put("my.prop[2]", "gamma");
        // also add a non‑indexed property to ensure it is ignored
        props.put("my.prop", "ignored");

        ConfigSource testSource = new ConfigSource() {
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

        // Build the SmallRyeConfig using the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Retrieve indexed properties for the prefix "my.prop"
        List<String> indexed = config.getIndexedProperties("my.prop");

        // Verify that the list contains the values in the correct order
        assertEquals(3, indexed.size());
        assertThat(indexed, contains("alpha", "beta", "gamma"));

        // Verify that a non‑existent prefix yields an empty list
        List<String> empty = config.getIndexedProperties("non.existent");
        assertTrue(empty.isEmpty());
    }
}
