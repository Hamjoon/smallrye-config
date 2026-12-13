package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfigBuilder#withSources(ConfigSourceProvider)}.
 */
public class SmallRyeConfigBuilder_withSources_23_SBTest {

    @Test
    public void testWithSources() {
        // Mock a ConfigSource that provides a single property
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        Map<String, String> props = Collections.singletonMap("test.key", "value");
        Mockito.when(mockSource.getProperties()).thenReturn(props);
        Mockito.when(mockSource.getValue("test.key")).thenReturn("value");
        Mockito.when(mockSource.getOrdinal()).thenReturn(100);
        Mockito.when(mockSource.getName()).thenReturn("mock-source");

        // Mock a ConfigSourceProvider that returns the above source
        ConfigSourceProvider provider = Mockito.mock(ConfigSourceProvider.class);
        Mockito.when(provider.getConfigSources(Mockito.any(ClassLoader.class)))
               .thenReturn(Collections.singletonList(mockSource));

        // Build the configuration using the provider
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSources(provider);
        SmallRyeConfig config = builder.build();

        // Verify that the provider was consulted
        Mockito.verify(provider).getConfigSources(Mockito.any(ClassLoader.class));

        // The property supplied by the mock source must be visible in the built config
        assertThat(config.getValue("test.key", String.class), is("value"));
    }
}
