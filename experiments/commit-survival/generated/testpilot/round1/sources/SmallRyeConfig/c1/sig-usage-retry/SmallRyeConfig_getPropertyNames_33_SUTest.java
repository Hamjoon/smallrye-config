package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItems;
import static org.junit.Assert.*;

public class SmallRyeConfig_getPropertyNames_33_SUTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a simple ConfigSource with known properties
        Map<String, String> props = new HashMap<>();
        props.put("test.prop1", "value1");
        props.put("test.prop2", "value2");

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
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                // Ensure it is picked up (default ordinal is 100)
                return 200;
            }

            // SmallRye adds this method to the ConfigSource SPI
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Retrieve the property names from the config
        Iterable<String> namesIterable = config.getPropertyNames();

        // Convert the Iterable to a Set for easy assertions
        Set<String> names = StreamSupport.stream(namesIterable.spliterator(), false)
                .collect(Collectors.toSet());

        // Verify that our custom properties are present
        assertThat(names, hasItems("test.prop1", "test.prop2"));

        // Additionally, ensure that the returned collection is not empty and contains at least the two we added
        assertTrue("Property names should contain at least the two test properties", names.size() >= 2);
    }
}
