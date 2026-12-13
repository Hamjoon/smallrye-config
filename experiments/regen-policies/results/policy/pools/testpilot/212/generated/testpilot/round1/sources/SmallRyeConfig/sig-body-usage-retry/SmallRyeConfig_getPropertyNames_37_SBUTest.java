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
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getPropertyNames_37_SBUTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a simple map‑based ConfigSource with known properties
        final Map<String, String> testProps = new HashMap<>();
        testProps.put("test.prop1", "value1");
        testProps.put("test.prop2", "value2");

        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(testProps);
            }

            @Override
            public String getValue(String propertyName) {
                return testProps.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // High enough to be considered
                return 500;
            }

            // New method required by the current ConfigSource contract
            @Override
            public Set<String> getPropertyNames() {
                return testProps.keySet();
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Retrieve the property names from the config
        Iterable<String> iterableNames = config.getPropertyNames();

        // Convert the Iterable to a Set for easy assertions
        Set<String> names = StreamSupport.stream(iterableNames.spliterator(), false)
                .collect(Collectors.toSet());

        // Verify that our test properties are present
        assertThat(names, hasItems("test.prop1", "test.prop2"));

        // Additionally, ensure that the set size is at least the number of test properties
        // (other config sources may contribute more names, which is fine)
        assertTrue("Expected at least 2 property names", names.size() >= 2);
    }
}
