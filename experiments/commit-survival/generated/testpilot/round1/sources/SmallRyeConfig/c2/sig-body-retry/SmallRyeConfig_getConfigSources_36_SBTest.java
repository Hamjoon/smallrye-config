package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfig#getConfigSources()}.
 */
public class SmallRyeConfig_getConfigSources_36_SBTest {

    @Test
    public void testGetConfigSources() {
        // Create a mock ConfigSource
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        Mockito.when(mockSource.getOrdinal()).thenReturn(100);
        Mockito.when(mockSource.getName()).thenReturn("testSource");
        Mockito.when(mockSource.getProperties()).thenReturn(Collections.emptyMap());

        // Build a SmallRyeConfig that contains the mock source.
        // The builder does not expose an addConfigSource method in the version used,
        // but it does provide a withSources(...) method that accepts var‑args.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mockSource)   // add the mock source to the configuration
                .build();

        // Retrieve the config sources from the config
        Iterable<ConfigSource> iterable = config.getConfigSources();
        assertNotNull("Config sources iterable must not be null", iterable);

        // Convert to a list for easier assertions
        List<ConfigSource> sources = new ArrayList<>();
        iterable.forEach(sources::add);

        // Verify that the iterable contains exactly the mock source we added
        assertThat("Config sources should contain the mock source in order",
                sources, Matchers.contains(mockSource));
    }
}
