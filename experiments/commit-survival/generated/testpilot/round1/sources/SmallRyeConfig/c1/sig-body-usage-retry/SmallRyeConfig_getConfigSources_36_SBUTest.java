package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.StreamSupport;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigSources_36_SBUTest {

    @Test
    public void testGetConfigSources() {
        // Prepare a distinct ConfigSource
        Map<String, String> props = new HashMap<>();
        props.put("my.test.key", "myValue");
        PropertiesConfigSource customSource = new PropertiesConfigSource(props, "my-test-source", 200);

        // Build a SmallRyeConfig that includes the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                // Explicit cast to ConfigSource to match the builder's method signature
                .addConfigSource((ConfigSource) customSource)
                .build();

        // Retrieve the iterable of ConfigSources
        Iterable<ConfigSource> sources = config.getConfigSources();

        // Verify that the custom source is present in the returned iterable
        boolean found = StreamSupport.stream(sources.spliterator(), false)
                .anyMatch(cs -> cs.getName().equals("my-test-source"));

        assertTrue("Custom ConfigSource should be present in getConfigSources()", found);
    }
}
