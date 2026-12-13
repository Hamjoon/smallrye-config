package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Tests for {@link SmallRyeConfig#getConfigSources()}.
 */
public class SmallRyeConfig_getConfigSources_36_SUTest {

    @Test
    public void testGetConfigSources() {
        // Create a simple Properties based ConfigSource with a distinct ordinal
        Properties props = new Properties();
        props.setProperty("my.prop", "myvalue");
        ConfigSource customSource = new PropertiesConfigSource(props, 500);

        // Build a SmallRyeConfig that includes only the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(customSource)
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
