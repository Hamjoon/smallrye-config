package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfig#getConfigSources()}.
 */
public class SmallRyeConfig_getConfigSources_36_SUTest {

    @Test
    public void testGetConfigSources() {
        // Create a simple ConfigSource with a distinct ordinal
        ConfigSource customSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                props.put("my.prop", "myvalue");
            }

            @Override
            public String getName() {
                return "customSource";
            }

            @Override
            public int getOrdinal() {
                return 500;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }
        };

        // Build a SmallRyeConfig that includes only the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(customSource)   // use the builder method that accepts ConfigSource(s)
                .build();

        // Retrieve the config sources from the built config
        Iterable<ConfigSource> iterableSources = config.getConfigSources();
        assertNotNull("Config sources iterable must not be null", iterableSources);

        // Materialise the iterable into a list for easier assertions
        List<ConfigSource> sourceList = new ArrayList<>();
        iterableSources.forEach(sourceList::add);

        // The custom source should be present in the returned collection
        assertThat("Custom ConfigSource should be present", sourceList, Matchers.hasItem(customSource));

        // Additionally verify that the source we receive has the expected ordinal and name
        boolean found = sourceList.stream()
                .anyMatch(cs -> cs.getOrdinal() == 500 && cs.getName().equals(customSource.getName()));
        assertTrue("Custom ConfigSource with correct ordinal and name must be present", found);
    }
}
