package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link SmallRyeConfig#getLatestPropertyNames()}.
 */
public class SmallRyeConfig_getLatestPropertyNames_38_SDTest {

    /**
     * Simple {@link ConfigSource} backed by a {@link Map}.
     */
    private static class SimpleMapConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleMapConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = Collections.unmodifiableMap(new HashMap<>(properties));
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

    @Test
    public void testGetLatestPropertyNames() {
        // Prepare two distinct config sources
        Map<String, String> source1Props = new HashMap<>();
        source1Props.put("alpha", "1");
        source1Props.put("beta", "2");

        Map<String, String> source2Props = new HashMap<>();
        source2Props.put("gamma", "3");
        source2Props.put("delta", "4");

        ConfigSource source1 = new SimpleMapConfigSource("source1", 100, source1Props);
        ConfigSource source2 = new SimpleMapConfigSource("source2", 200, source2Props);

        // Build the SmallRyeConfig instance with the two sources.
        // The SmallRyeConfigBuilder API provides addConfigSources(...) for adding several sources at once.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSources(source1, source2)
                .build();

        // Retrieve the latest property names
        Iterable<String> latestNamesIterable = config.getLatestPropertyNames();

        // Convert the Iterable to a Set for easy assertions
        Set<String> latestNames = new HashSet<>();
        for (String name : latestNamesIterable) {
            latestNames.add(name);
        }

        // Expected property names from both sources
        Set<String> expectedNames = new HashSet<>();
        expectedNames.addAll(source1Props.keySet());
        expectedNames.addAll(source2Props.keySet());

        // Verify that the latest property names contain exactly the expected keys
        assertEquals("The number of property names returned is incorrect",
                expectedNames.size(), latestNames.size());
        assertTrue("The latest property names do not contain all expected keys",
                latestNames.containsAll(expectedNames));

        // Additionally, use Hamcrest to assert order‑independent containment
        assertThat("Property names mismatch",
                latestNames, containsInAnyOrder(expectedNames.toArray()));

        // Call getLatestPropertyNames a second time to ensure it returns a fresh view (not a stale cached one)
        Iterable<String> secondCall = config.getLatestPropertyNames();
        Set<String> secondSet = new HashSet<>();
        for (String name : secondCall) {
            secondSet.add(name);
        }
        assertEquals("Subsequent call to getLatestPropertyNames returned a different set",
                latestNames, secondSet);
    }
}
