package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getPropertyNames_34_SDTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a simple ConfigSource with a known set of properties
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        props.put("baz", "qux");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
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
                // Ensure it is considered (default ordinal is 100)
                return 200;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Return the keys of the underlying map
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Retrieve the property names
        Iterable<String> iterableNames = config.getPropertyNames();
        assertNotNull("Property names iterable must not be null", iterableNames);

        // Collect the names into a Set for easy verification
        Set<String> nameSet = new HashSet<>();
        iterableNames.forEach(nameSet::add);

        // Expected set of property names
        Set<String> expected = new HashSet<>(Arrays.asList("foo", "baz"));

        assertEquals("The returned property names should match the source's keys", expected, nameSet);
    }
}
