package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverSources_7_STest {

    @Test
    public void testDiscoverSources() {
        // Create a fresh builder – it should discover the default config sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test
        List<ConfigSource> sources = builder.discoverSources();

        // Basic sanity checks
        assertNotNull("discoverSources() must not return null", sources);
        assertFalse("discoverSources() must return at least one ConfigSource", sources.isEmpty());

        // The default configuration must contain a System Properties source
        boolean hasSystemProperties = sources.stream()
                .anyMatch(cs -> cs.getName() != null && cs.getName().toLowerCase().contains("system"));
        assertTrue("The discovered sources should contain a System Properties source", hasSystemProperties);

        // The default configuration must contain an Environment Variables source
        boolean hasEnv = sources.stream()
                .anyMatch(cs -> cs.getName() != null && cs.getName().toLowerCase().contains("env"));
        assertTrue("The discovered sources should contain an Environment Variables source", hasEnv);
    }
}
