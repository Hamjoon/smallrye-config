package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverSources_7_SBTest {

    @Test
    public void testDiscoverSources() {
        // Create a builder with the default class loader.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test.
        List<ConfigSource> discovered = builder.discoverSources();

        // The ServiceLoader based discovery should return an empty list in a clean test environment.
        assertNotNull("discoverSources() must never return null", discovered);
        assertTrue("Expected no ConfigSource instances to be discovered", discovered.isEmpty());
    }
}
