package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfig#getConfigSources(Class)}.
 */
public class SmallRyeConfig_getConfigSources_38_STest {

    /**
     * Verifies that {@code getConfigSources(Class)} returns the expected config sources for
     * the requested type, and returns an empty iterable for unrelated types.
     */
    @Test
    public void testGetConfigSources() {
        // two simple config sources
        SimpleConfigSource cs1 = new SimpleConfigSource("cs1", 100,
                Collections.singletonMap("key1", "value1"));
        SimpleConfigSource cs2 = new SimpleConfigSource("cs2", 200,
                Collections.singletonMap("key2", "value2"));

        // build a SmallRyeConfig containing the two sources
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(cs1)
                .addConfigSource(cs2)
                .build();

        // 1️⃣ Retrieve all ConfigSource instances
        Iterable<ConfigSource> allSources = config.getConfigSources(ConfigSource.class);
        List<ConfigSource> allList = new ArrayList<>();
        allSources.forEach(allList::add);
        assertThat("All ConfigSource instances should be returned",
                allList, containsInAnyOrder(cs1, cs2));

        // 2️⃣ Retrieve only SimpleConfigSource instances (the concrete class we added)
        Iterable<SimpleConfigSource> specificSources = config.getConfigSources(SimpleConfigSource.class);
        List<SimpleConfigSource> specificList = new ArrayList<>();
        specificSources.forEach(specificList::add);
        assertThat("Specific SimpleConfigSource instances should be returned",
                specificList, containsInAnyOrder(cs1, cs2));

        // 3️⃣ Request a type that none of the added sources implement
        Iterable<ConfigSourceInterceptor> none = config.getConfigSources(ConfigSourceInterceptor.class);
        assertFalse("No ConfigSourceInterceptor instances should be present", none.iterator().hasNext());
    }

    /**
     * Minimal {@link ConfigSource} implementation used for the test.
     */
    static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
            // make a defensive copy to avoid accidental mutation
            this.properties = new HashMap<>(properties);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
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
        public String toString() {
            return "SimpleConfigSource{name='" + name + "', ordinal=" + ordinal + '}';
        }
    }
}
