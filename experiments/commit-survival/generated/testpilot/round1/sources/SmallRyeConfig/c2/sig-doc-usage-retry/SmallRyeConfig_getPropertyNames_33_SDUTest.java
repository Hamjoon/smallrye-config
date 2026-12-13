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
        // Prepare a simple map‑backed ConfigSource
        final Map<String, String> testData = new HashMap<>();
        testData.put("my.prop", "1234");
        testData.put("another.prop", "value");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return testData;
            }

            @Override
            public String getValue(String propertyName) {
                return testData.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // Use a non‑default ordinal to avoid mixing with system properties
                return 275;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Return the set of keys present in the underlying map
                return testData.keySet();
            }
        };

        // Build a SmallRyeConfig that only contains our test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)   // no default sources, only the map source
                .build();

        // Retrieve the property names
        Iterable<String> namesIterable = config.getPropertyNames();
        assertNotNull("getPropertyNames() must not return null", namesIterable);

        // Convert to a Set for easy assertions
        Set<String> names = new HashSet<>();
        namesIterable.forEach(names::add);

        // Verify that exactly the keys we supplied are present
        assertEquals("Unexpected number of property names", testData.size(), names.size());
        assertTrue("Missing property name: my.prop", names.contains("my.prop"));
        assertTrue("Missing property name: another.prop", names.contains("another.prop"));
        // Ensure no extra keys are present
        assertTrue("Returned property names differ from expected", names.containsAll(testData.keySet()));
    }
}
