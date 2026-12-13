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

import static org.junit.Assert.*;

public class SmallRyeConfig_getPropertyNames_33_SBDUTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a simple ConfigSource with known properties
        final Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        props.put("baz", "qux");

        ConfigSource testSource = new ConfigSource() {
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
                // Ordinal high enough to be considered, but not interfering with defaults
                return 100;
            }

            // Added for compatibility with the current ConfigSource API
            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig with only our test source (no default sources)
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)   // add only the custom source
                .build();

        // Retrieve the property names from the config
        Iterable<String> iterableNames = config.getPropertyNames();

        // Convert the Iterable to a Set for easy assertion
        Set<String> actualNames = new HashSet<>();
        iterableNames.forEach(actualNames::add);

        // Expected property names are exactly those we put into the source
        Set<String> expectedNames = new HashSet<>(props.keySet());

        assertEquals("The property names returned by SmallRyeConfig#getPropertyNames() " +
                     "should match the keys defined in the custom ConfigSource",
                     expectedNames, actualNames);
    }
}
