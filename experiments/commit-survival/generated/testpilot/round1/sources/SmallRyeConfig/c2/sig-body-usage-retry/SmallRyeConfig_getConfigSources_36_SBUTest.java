package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;
import org.mockito.Mockito;

public class SmallRyeConfig_getConfigSources_36_SBUTest {

    @Test
    public void testGetConfigSources() {
        // Create a mock ConfigSource
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        // Build a SmallRyeConfig that contains only the mock source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSources(mockSource)   // <-- use the var‑args method that exists
                .build();

        // Retrieve the config sources from the config
        Iterable<ConfigSource> sources = config.getConfigSources();

        // Verify that the iterable contains the mock source
        assertThat(sources, hasItem(mockSource));
    }
}
