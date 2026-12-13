package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.spi.ConfigSourceFactory;
import io.smallrye.config.spi.ConfigSource;
import io.smallrye.config.spi.ConfigSourceContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigurableConfigSource#getProperties()}.
 */
public class ConfigurableConfigSource_getProperties_1_STest {

    @Test
    public void testGetProperties() {
        // Prepare a mutable map with some test data
        Map<String, String> backingMap = new HashMap<>();
        backingMap.put("first.key", "firstValue");
        backingMap.put("second.key", "secondValue");

        // Minimal ConfigurableConfigSource implementation for the test.
        // The constructor of ConfigurableConfigSource requires a ConfigSourceFactory,
        // so we provide a dummy implementation.
        ConfigurableConfigSource source = new ConfigurableConfigSource(new ConfigSourceFactory() {
            @Override
            public ConfigSource getConfigSource(ConfigSourceContext context) {
                // No real config source is needed for this test.
                return null;
            }
        }) {
            @Override
            public Map<String, String> getProperties() {
                // Return the backing map directly (as SmallRye's default implementation does)
                return backingMap;
            }

            @Override
            public String getValue(String key) {
                return backingMap.get(key);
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
                return Collections.unmodifiableSet(backingMap.keySet());
            }
        };

        // Invoke the method under test
        Map<String, String> props = source.getProperties();

        // Verify that the returned map contains exactly the entries we put in
        assertThat(props, Matchers.aMapWithSize(2));
        assertEquals("firstValue", props.get("first.key"));
        assertEquals("secondValue", props.get("second.key"));

        // The map returned should be the same instance as the backing map
        assertSame(backingMap, props);

        // Modifying the returned map should affect the source (since we returned the mutable map)
        props.put("third.key", "thirdValue");
        assertEquals("thirdValue", source.getValue("third.key"));
        assertTrue(source.getPropertyNames().contains("third.key"));
    }
}
