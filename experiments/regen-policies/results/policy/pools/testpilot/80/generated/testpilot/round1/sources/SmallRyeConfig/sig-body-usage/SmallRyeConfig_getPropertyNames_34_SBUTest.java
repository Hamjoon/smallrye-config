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
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfig#getPropertyNames()}.
 */
public class SmallRyeConfig_getPropertyNames_34_SBUTest {

    @Test
    public void testGetPropertyNames() {
        // First config source with two properties
        ConfigSource source1 = new ConfigSource() {
            private final Map<String, String> props;
            {
                Map<String, String> m = new HashMap<>();
                m.put("a", "1");
                m.put("b", "2");
                props = Collections.unmodifiableMap(m);
            }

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
                return "source1";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public java.util.Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Second config source with overlapping and new property
        ConfigSource source2 = new ConfigSource() {
            private final Map<String, String> props;
            {
                Map<String, String> m = new HashMap<>();
                m.put("b", "override");
                m.put("c", "3");
                props = Collections.unmodifiableMap(m);
            }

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
                return "source2";
            }

            @Override
            public int getOrdinal() {
                return 200; // higher ordinal, should win for value of "b"
            }

            @Override
            public java.util.Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the two sources
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source1, source2)
                .build();

        // Retrieve the property names
        Iterable<String> iterableNames = config.getPropertyNames();

        // Convert to a list for easier assertions
        List<String> names = new ArrayList<>();
        iterableNames.forEach(names::add);

        // Verify that all expected property names are present, regardless of order
        assertThat(names, Matchers.containsInAnyOrder("a", "b", "c"));

        // Additionally, ensure there are exactly three distinct names
        assertEquals(3, names.size());
    }
}
