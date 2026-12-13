package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link SmallRyeConfigBuilder#discoverSources()} method.
 * The method should discover the default configuration sources that are
 * provided by SmallRye Config (e.g., system properties and environment variables).
 */
public class SmallRyeConfigBuilder_discoverSources_7_SBTest {

    @Test
    public void testDiscoverSources() {
        // Build a fresh config builder – it uses the default class loader.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test.
        List<ConfigSource> discovered = builder.discoverSources();

        // Basic sanity checks.
        assertNotNull("discoverSources() must not return null", discovered);
        assertFalse("discoverSources() must return at least one ConfigSource", discovered.isEmpty());

        // Extract the names of the discovered sources for easier assertions.
        List<String> sourceNames = discovered.stream()
                .map(ConfigSource::getName)
                .collect(Collectors.toList());

        // SmallRye Config always provides a System Properties source and an
        // Environment Variables source. Verify that at least the System
        // Properties source is present.
        assertThat("System properties ConfigSource should be discovered",
                sourceNames, Matchers.hasItem("System properties"));
    }
}
