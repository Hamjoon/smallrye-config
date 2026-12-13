package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceLoader;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SmallRyeConfigBuilder_discoverSources_7_STest {

    @Test
    public void testDiscoverSources() {
        // Create a mock ConfigSource that will be returned by our custom loader
        ConfigSource mockSource = mock(ConfigSource.class);
        when(mockSource.getName()).thenReturn("mock-source");
        when(mockSource.getOrdinal()).thenReturn(100);
        when(mockSource.getProperties()).thenReturn(Collections.emptyMap());

        // Create a mock ConfigSourceLoader that returns the mock ConfigSource
        ConfigSourceLoader mockLoader = mock(ConfigSourceLoader.class);
        when(mockLoader.loadConfigSources(any())).thenReturn(Collections.singletonList(mockSource));

        // Build the configuration builder and register the mock loader
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.addConfigSourceLoader(mockLoader);

        // Invoke the method under test
        List<ConfigSource> discovered = builder.discoverSources();

        // Verify that the mock loader was consulted
        verify(mockLoader).loadConfigSources(any());

        // The discovered list must contain our mock source
        assertTrue("Discovered sources should contain the mock source", discovered.contains(mockSource));

        // There should be at least one source (the mock source plus the default ones)
        assertFalse("Discovered sources should not be empty", discovered.isEmpty());
    }
}
