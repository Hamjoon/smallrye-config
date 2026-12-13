package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;

public class SmallRyeConfigBuilder_addDefaultSources_11_SBTest {

    @Test
    public void testAddDefaultSources() {
        // Create a fresh builder and enable the default sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.addDefaultSources();

        // Build the configuration
        SmallRyeConfig config = builder.build();

        // Basic sanity checks
        assertNotNull("Config should not be null after build()", config);

        // Retrieve the list of config sources that were added
        // config.getConfigSources() returns an Iterable, so we copy it into a List for easier handling
        Iterable<ConfigSource> iterable = config.getConfigSources();
        List<ConfigSource> sources = new ArrayList<>();
        iterable.forEach(sources::add);

        // The default sources should have added at least one source
        assertFalse("Config sources list should not be empty when default sources are added", sources.isEmpty());

        // Verify that the typical default sources (system properties and environment variables) are present
        boolean hasSystemProperties = sources.stream()
                .anyMatch(cs -> cs.getName().toLowerCase().contains("system"));
        boolean hasEnvVariables = sources.stream()
                .anyMatch(cs -> cs.getName().toLowerCase().contains("env"));

        assertTrue("System properties config source should be present", hasSystemProperties);
        assertTrue("Environment variables config source should be present", hasEnvVariables);
    }
}
