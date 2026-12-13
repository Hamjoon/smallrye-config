package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.junit.Assert.*;

public class SmallRyeConfig_getPropertyNames_34_SBTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a simple ConfigSource with two properties
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        props.put("baz", "qux");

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
                return 100;
            }

            // New method required by the current ConfigSource contract
            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)   // use the current API to add a ConfigSource
                .build();

        // Retrieve the property names via the method under test
        Iterable<String> namesIterable = config.getPropertyNames();

        // Convert the Iterable to a Set for easy assertions
        Set<String> names = StreamSupport.stream(namesIterable.spliterator(), false)
                .collect(Collectors.toSet());

        // Verify that both property names are present and no extra names exist
        assertEquals("Unexpected number of property names", 2, names.size());
        assertTrue("Missing property name 'foo'", names.contains("foo"));
        assertTrue("Missing property name 'baz'", names.contains("baz"));
    }
}
