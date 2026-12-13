package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link SmallRyeConfig#getPropertyNames()}.
 */
public class SmallRyeConfig_getPropertyNames_33_STest {

    @Test
    public void testGetPropertyNames() {
        // First config source with two properties
        Map<String, String> map1 = new HashMap<>();
        map1.put("a", "1");
        map1.put("b", "2");
        ConfigSource source1 = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(map1);
            }

            @Override
            public String getValue(String propertyName) {
                return map1.get(propertyName);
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
                return Collections.unmodifiableSet(map1.keySet());
            }
        };

        // Second config source with overlapping and new properties
        Map<String, String> map2 = new HashMap<>();
        map2.put("b", "3"); // overrides "b" from source1
        map2.put("c", "4");
        ConfigSource source2 = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(map2);
            }

            @Override
            public String getValue(String propertyName) {
                return map2.get(propertyName);
            }

            @Override
            public String getName() {
                return "source2";
            }

            @Override
            public int getOrdinal() {
                return 200; // higher ordinal, will win for duplicate keys
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(map2.keySet());
            }
        };

        // Build the SmallRyeConfig with the two sources
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source1, source2)
                .build();

        // Retrieve the property names
        Iterable<String> propertyNames = config.getPropertyNames();

        // Verify that the iterable contains exactly the three distinct keys: a, b, c
        assertThat(propertyNames, Matchers.containsInAnyOrder("a", "b", "c"));
    }
}
