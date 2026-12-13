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

public class SmallRyeConfig_getPropertyNames_33_STest {

    @Test
    public void testGetPropertyNames() {
        // First config source with two properties
        ConfigSource source1 = new ConfigSource() {
            private final Map<String, String> props = new HashMap<String, String>() {{
                put("foo", "bar");
                put("baz", "qux");
            }};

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
                return "source1";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Return an unmodifiable view of the property names
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Second config source with one property (different name)
        ConfigSource source2 = new ConfigSource() {
            private final Map<String, String> props = new HashMap<String, String>() {{
                put("alpha", "beta");
            }};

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
                return "source2";
            }

            @Override
            public int getOrdinal() {
                return 200;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Return an unmodifiable view of the property names
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig with the two sources
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source1, source2)
                .build();

        // Collect the property names returned by getPropertyNames()
        Set<String> actualNames = new HashSet<>();
        for (String name : config.getPropertyNames()) {
            actualNames.add(name);
        }

        // Expected set of property names
        Set<String> expectedNames = new HashSet<>();
        expectedNames.add("foo");
        expectedNames.add("baz");
        expectedNames.add("alpha");

        // Verify that the returned names match the expected ones
        assertEquals("Property names returned by SmallRyeConfig#getPropertyNames() are incorrect",
                expectedNames, actualNames);
    }
}
