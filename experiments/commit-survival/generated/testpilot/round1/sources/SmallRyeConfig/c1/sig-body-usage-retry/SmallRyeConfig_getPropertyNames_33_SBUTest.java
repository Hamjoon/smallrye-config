package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class SmallRyeConfig_getPropertyNames_33_SBUTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a simple in‑memory config source
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "1234");
        props.put("another.prop", "value");

        ConfigSource testSource = new ConfigSource() {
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
                // Ordinal higher than default sources to ensure it is used
                return 300;
            }

            // New method in recent ConfigSource API
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)   // use the current builder API
                .build();

        // Retrieve the property names
        Iterable<String> iterableNames = config.getPropertyNames();
        assertNotNull("Property names iterable must not be null", iterableNames);

        // Convert to a Set for easier assertions
        Set<String> nameSet = new HashSet<>();
        iterableNames.forEach(nameSet::add);

        // Verify that all expected property names are present
        assertThat(nameSet, containsInAnyOrder("my.prop", "another.prop"));
        assertEquals("Exactly two property names should be reported", 2, nameSet.size());
    }
}
