package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;

import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class SmallRyeConfig_getPropertyNames_37_SBTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a simple ConfigSource with known properties
        Map<String, String> props = new HashMap<>();
        props.put("my.prop1", "value1");
        props.put("my.prop2", "value2");

        ConfigSource testSource = new ConfigSource() {
            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                // default ordinal
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Retrieve the property names
        Iterable<String> namesIterable = config.getPropertyNames();
        assertNotNull("Property names iterable must not be null", namesIterable);

        // Convert to a Set for easy assertions
        Set<String> names = StreamSupport.stream(namesIterable.spliterator(), false)
                                         .collect(Collectors.toSet());

        // Verify that both expected property names are present
        assertThat("Config should contain the expected property names",
                names, containsInAnyOrder("my.prop1", "my.prop2"));

        // Also verify that no extra properties are present
        assertEquals("Exactly two property names should be returned", 2, names.size());
    }
}
