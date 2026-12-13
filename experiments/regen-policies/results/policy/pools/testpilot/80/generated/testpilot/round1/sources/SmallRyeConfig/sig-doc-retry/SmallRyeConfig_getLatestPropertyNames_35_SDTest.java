package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItems;

/**
 * Fixed test that verifies {@link SmallRyeConfig#getLatestPropertyNames()} returns an up‑to‑date
 * collection of property names after the underlying {@link ConfigSource} changes.
 */
public class SmallRyeConfig_getLatestPropertyNames_35_SDTest {

    @Test
    public void testGetLatestPropertyNames() {
        // --- 1. Prepare a mutable map‑backed ConfigSource
        Map<String, String> mutableMap = new HashMap<>();
        mutableMap.put("first.key", "firstValue");

        ConfigSource mutableSource = new SimpleMapConfigSource("mutable-source", mutableMap, 100);

        // --- 2. Build the configuration
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                // SmallRyeConfigBuilder does not expose a direct addConfigSource method in the
                // version used for this test; instead we add the source via the generic
                // addConfigSource method defined in the ConfigBuilder interface.
                .addConfigSource(mutableSource)
                .build();

        // Force the internal cache to be populated (optional, but mirrors typical usage)
        config.getPropertyNames();

        // --- 3. Mutate the underlying map – add a new property
        mutableMap.put("second.key", "secondValue");

        // --- 4. Retrieve the *latest* property names
        Iterable<String> latestNames = config.getLatestPropertyNames();

        // Convert to a Set for easier assertions
        Set<String> nameSet = toSet(latestNames);

        // --- 5. Verify that both the original and the newly added keys are present
        assertThat(nameSet, hasItems("first.key", "second.key"));
    }

    // Helper to turn an Iterable into a Set
    private static Set<String> toSet(Iterable<String> iterable) {
        java.util.HashSet<String> set = new java.util.HashSet<>();
        for (String s : iterable) {
            set.add(s);
        }
        return set;
    }

    /**
     * Simple mutable {@link ConfigSource} backed by a {@link Map}.
     */
    private static class SimpleMapConfigSource implements ConfigSource {
        private final String name;
        private final Map<String, String> map;
        private final int ordinal;

        SimpleMapConfigSource(String name, Map<String, String> map, int ordinal) {
            this.name = name;
            this.map = map;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            // Return an unmodifiable view to avoid accidental external mutation
            return Collections.unmodifiableMap(map);
        }

        @Override
        public String getValue(String propertyName) {
            return map.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        // The ConfigSource interface now requires an explicit implementation of
        // getPropertyNames(). Returning the current key set ensures the source
        // reflects any mutations performed on the underlying map.
        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(map.keySet());
        }
    }
}
