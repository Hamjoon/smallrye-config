package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getPropertyNames_33_SDUTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a deterministic ConfigSource with two properties
        final Map<String, String> props = new HashMap<>();
        props.put("test.prop.one", "value1");
        props.put("test.prop.two", "value2");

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
                // Ordinal higher than default sources to guarantee inclusion
                return 300;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Return the set of property names this source provides
                return new HashSet<>(props.keySet());
            }
        };

        // Build the SmallRyeConfig with only the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)   // 'addConfigSource' was removed; use 'withSources' instead
                .build();

        // Retrieve the property names
        Iterable<String> iterableNames = config.getPropertyNames();

        // Convert to a Set for easy assertions
        Set<String> nameSet = new HashSet<>();
        iterableNames.forEach(nameSet::add);

        // Verify that both property names are present and no others
        assertEquals("Exactly two property names should be reported", 2, nameSet.size());
        assertTrue("Property 'test.prop.one' should be present", nameSet.contains("test.prop.one"));
        assertTrue("Property 'test.prop.two' should be present", nameSet.contains("test.prop.two"));
        assertThat("No unexpected property names",
                nameSet,
                org.hamcrest.Matchers.containsInAnyOrder("test.prop.one", "test.prop.two"));
    }
}
