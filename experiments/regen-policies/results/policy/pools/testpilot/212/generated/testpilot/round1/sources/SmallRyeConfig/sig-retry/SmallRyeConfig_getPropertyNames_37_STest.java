package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getPropertyNames_37_STest {

    @Test
    public void testGetPropertyNames() {
        // Create a simple ConfigSource that supplies two properties
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<String, String>() {{
                put("my.prop1", "value1");
                put("my.prop2", "value2");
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
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                // Ensure it overrides any default source
                return 500;
            }

            // Added to satisfy the ConfigSource contract in newer versions
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Retrieve the property names
        Iterable<String> namesIterable = config.getPropertyNames();

        // Convert to a Set for easy assertions
        Set<String> names = new HashSet<>();
        for (String name : namesIterable) {
            names.add(name);
        }

        // Basic sanity checks
        assertThat("Property names should contain at least the two test properties", names, hasItems("my.prop1", "my.prop2"));
        assertThat("There should be at least two property names", names.size(), greaterThanOrEqualTo(2));

        // Verify the Iterable works as expected (multiple iterations should be possible)
        Iterator<String> iterator1 = namesIterable.iterator();
        Iterator<String> iterator2 = namesIterable.iterator();
        assertThat("Iterators should not be the same instance", iterator1, not(sameInstance(iterator2)));
        // Ensure both iterators can iterate over the same elements
        Set<String> iterated1 = new HashSet<>();
        while (iterator1.hasNext()) {
            iterated1.add(iterator1.next());
        }
        Set<String> iterated2 = new HashSet<>();
        while (iterator2.hasNext()) {
            iterated2.add(iterator2.next());
        }
        assertThat(iterated1, is(names));
        assertThat(iterated2, is(names));
    }
}
