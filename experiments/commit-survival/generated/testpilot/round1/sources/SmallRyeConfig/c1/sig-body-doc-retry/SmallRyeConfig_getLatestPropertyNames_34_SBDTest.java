package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link SmallRyeConfig#getLatestPropertyNames()}.
 */
public class SmallRyeConfig_getLatestPropertyNames_34_SBDTest {

    /**
     * Verifies that {@code getLatestPropertyNames()} returns an up‑to‑date iterable
     * containing all property names contributed by the configured {@link ConfigSource}s.
     */
    @Test
    public void testGetLatestPropertyNames() {
        // first config source
        Map<String, String> map1 = new HashMap<>();
        map1.put("alpha", "1");
        map1.put("beta", "2");

        // second config source
        Map<String, String> map2 = new HashMap<>();
        map2.put("gamma", "3");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(
                        new SimpleMapConfigSource("source1", map1),
                        new SimpleMapConfigSource("source2", map2))
                .build();

        // first retrieval
        Iterable<String> names = config.getLatestPropertyNames();
        Set<String> nameSet = new HashSet<>();
        names.forEach(nameSet::add);
        assertThat(nameSet, Matchers.hasItems("alpha", "beta", "gamma"));

        // second retrieval – should be fresh but contain the same elements
        Iterable<String> namesAgain = config.getLatestPropertyNames();
        Set<String> nameSetAgain = new HashSet<>();
        namesAgain.forEach(nameSetAgain::add);
        assertEquals(nameSet, nameSetAgain);
    }

    /**
     * Minimal {@link ConfigSource} implementation backed by a {@link Map}.
     */
    private static class SimpleMapConfigSource implements ConfigSource {
        private final String name;
        private final Map<String, String> properties;

        SimpleMapConfigSource(String name, Map<String, String> properties) {
            this.name = name;
            this.properties = new HashMap<>(properties);
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String key) {
            return properties.get(key);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            // default ordinal for user‑provided sources
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }
}
