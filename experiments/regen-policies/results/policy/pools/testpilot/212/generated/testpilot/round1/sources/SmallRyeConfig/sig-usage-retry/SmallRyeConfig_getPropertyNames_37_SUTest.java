package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Tests for {@link SmallRyeConfig#getPropertyNames()}.
 */
public class SmallRyeConfig_getPropertyNames_37_SUTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a simple in‑memory ConfigSource
        final Map<String, String> props = new HashMap<>();
        props.put("my.prop.one", "value1");
        props.put("my.prop.two", "value2");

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
                // Ensure it is taken into account
                return 300;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)   // add the custom ConfigSource
                .build();

        // Retrieve the property names
        Iterable<String> namesIterable = config.getPropertyNames();

        // Convert the Iterable to a Set for easy assertions
        Set<String> names = StreamSupport.stream(namesIterable.spliterator(), false)
                .collect(Collectors.toSet());

        // Verify that the returned set contains exactly the keys we defined
        assertThat(names, Matchers.containsInAnyOrder("my.prop.one", "my.prop.two"));
        // Also verify the size matches
        assertEquals(2, names.size());
    }
}
