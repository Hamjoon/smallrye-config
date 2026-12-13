package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

import static org.junit.Assert.*;

public class SmallRyeConfig_getLatestPropertyNames_34_SDTest {

    /**
     * A mutable {@link ConfigSource} backed by a {@link Map}.  The map can be changed after the
     * {@link SmallRyeConfig} instance has been built, allowing us to verify that
     * {@code SmallRyeConfig#getLatestPropertyNames()} reflects the current state of the underlying
     * sources rather than a cached snapshot.
     */
    private static final class MutableMapConfigSource implements ConfigSource {
        private final String name;
        private final Map<String, String> map;
        private final int ordinal;

        MutableMapConfigSource(String name, Map<String, String> map, int ordinal) {
            this.name = name;
            this.map = map;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            // Return the live map – SmallRyeConfig will read directly from it.
            return map;
        }

        @Override
        public Set<String> getPropertyNames() {
            return map.keySet();
        }

        @Override
        public String getValue(String key) {
            return map.get(key);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }
    }

    @Test
    public void testGetLatestPropertyNames() {
        // ----------------------------------------------------------------------
        // 1. Build a configuration with a mutable source containing a single entry.
        // ----------------------------------------------------------------------
        Map<String, String> mutableMap = new HashMap<>();
        mutableMap.put("initial.key", "initialValue");

        ConfigSource mutableSource = new MutableMapConfigSource(
                "mutable-source",
                mutableMap,
                100 // ordinal – higher than default to ensure visibility
        );

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mutableSource)
                .build();

        // ----------------------------------------------------------------------
        // 2. Capture the property names before any mutation.
        // ----------------------------------------------------------------------
        Set<String> firstSnapshot = toSet(config.getLatestPropertyNames());

        assertTrue("Initial snapshot must contain the original key",
                firstSnapshot.contains("initial.key"));
        assertFalse("Initial snapshot must not contain the later added key",
                firstSnapshot.contains("added.later"));

        // ----------------------------------------------------------------------
        // 3. Mutate the underlying map – add a new property.
        // ----------------------------------------------------------------------
        mutableMap.put("added.later", "newValue");

        // ----------------------------------------------------------------------
        // 4. Retrieve the property names again using getLatestPropertyNames().
        //    The new key must now be present, proving that the method does not
        //    rely on a cached collection.
        // ----------------------------------------------------------------------
        Set<String> secondSnapshot = toSet(config.getLatestPropertyNames());

        assertTrue("Second snapshot must still contain the original key",
                secondSnapshot.contains("initial.key"));
        assertTrue("Second snapshot must contain the key added after the first call",
                secondSnapshot.contains("added.later"));

        // ----------------------------------------------------------------------
        // 5. Verify that each call returns a fresh Iterable (i.e., the
        //    underlying collection is not the same object as the previous one).
        // ----------------------------------------------------------------------
        assertNotSame("Each call should return a new Iterable instance",
                config.getLatestPropertyNames(),
                config.getLatestPropertyNames());
    }

    /**
     * Helper that materialises an {@link Iterable} of {@link String}s into a {@link Set}.
     */
    private static Set<String> toSet(Iterable<String> iterable) {
        Set<String> set = new HashSet<>();
        for (String s : iterable) {
            set.add(s);
        }
        return Collections.unmodifiableSet(set);
    }
}
