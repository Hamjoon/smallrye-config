package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

public class SmallRyeConfig_getOptionalValues_29_SBTest {

    @Test
    public void testGetOptionalValues() {
        // Prepare configuration properties that represent a map of collections
        Map<String, String> props = new HashMap<>();
        props.put("my.map.key1[0]", "1");
        props.put("my.map.key1[1]", "2");
        props.put("my.map.key2[0]", "3");

        // Minimal ConfigSource implementation backed by the map above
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

        // Build the SmallRyeConfig instance with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .withSources(source)
                .build();

        // Use the method under test: map of String keys to List<Integer> values
        IntFunction<ArrayList<Integer>> collectionFactory = ArrayList::new;
        Optional<Map<String, ArrayList<Integer>>> optionalMap = config.getOptionalValues(
                "my.map", String.class, Integer.class, collectionFactory);

        // Verify that the optional is present and contains the expected data
        assertTrue("Optional should be present", optionalMap.isPresent());
        Map<String, ArrayList<Integer>> map = optionalMap.get();

        assertEquals("Map should contain two keys", 2, map.size());
        assertThat("Values for key1 should be [1, 2]", map.get("key1"), contains(1, 2));
        assertThat("Values for key2 should be [3]", map.get("key2"), contains(3));

        // Verify that a non‑existent prefix yields an empty Optional
        Optional<Map<String, ArrayList<Integer>>> missing = config.getOptionalValues(
                "non.existent", String.class, Integer.class, collectionFactory);
        assertFalse("Optional should be empty for missing prefix", missing.isPresent());
    }
}
