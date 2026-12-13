package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link SmallRyeConfig#getPropertyNames()}.
 */
public class SmallRyeConfig_getPropertyNames_33_SDTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a simple map‑backed ConfigSource
        Map<String, String> data = new HashMap<>();
        data.put("my.prop.one", "value1");
        data.put("my.prop.two", "value2");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return data;
            }

            @Override
            public String getValue(String propertyName) {
                return data.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // SmallRye / MicroProfile ConfigSource also requires getPropertyNames()
            @Override
            public Iterable<String> getPropertyNames() {
                return data.keySet();
            }
        };

        // Build the configuration with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Retrieve the property names
        Iterable<String> iterableNames = config.getPropertyNames();

        // Convert to a List for easier assertion handling
        List<String> names = new ArrayList<>();
        iterableNames.forEach(names::add);

        // Verify that both keys are present (order is not guaranteed)
        assertThat(names, Matchers.containsInAnyOrder("my.prop.one", "my.prop.two"));
    }
}
