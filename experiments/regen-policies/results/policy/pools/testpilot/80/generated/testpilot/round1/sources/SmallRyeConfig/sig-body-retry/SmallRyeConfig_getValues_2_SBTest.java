package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link SmallRyeConfig#getValues(String, Class)}.
 */
public class SmallRyeConfig_getValues_2_SBTest {

    @Test
    public void testGetValues() {
        // Create a config source that provides a comma‑separated list of integers.
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.list", "10,20,30");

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
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the custom source.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // 1. Verify that the list is correctly split and converted to Integer.
        List<Integer> intValues = config.getValues("my.list", Integer.class);
        assertThat("The list should contain three integer values in order",
                intValues, Matchers.contains(10, 20, 30));

        // 2. Verify that requesting a non‑existent property yields an empty list.
        List<String> missing = config.getValues("does.not.exist", String.class);
        assertTrue("Missing property should return an empty list", missing.isEmpty());
    }
}
