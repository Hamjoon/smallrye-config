package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SmallRyeConfigBuilder_withSources_21_STest {

    @Test
    public void testWithSources() {
        // ---- Arrange -------------------------------------------------------
        // Mock a ConfigSource that returns a single property
        ConfigSource mockSource = mock(ConfigSource.class);
        when(mockSource.getName()).thenReturn("test-source");
        when(mockSource.getOrdinal()).thenReturn(100);
        Map<String, String> props = Collections.singletonMap("my.key", "myValue");
        when(mockSource.getProperties()).thenReturn(props);
        when(mockSource.getValue("my.key")).thenReturn("myValue");

        // Mock a ConfigSourceFactory that always returns the above source
        ConfigSourceFactory mockFactory = mock(ConfigSourceFactory.class);
        ConfigSourceContext dummyContext = mock(ConfigSourceContext.class);
        when(mockFactory.getPriority()).thenReturn(0);
        when(mockFactory.getConfigSources(dummyContext)).thenReturn(Collections.singletonList(mockSource));
        // The older API (createConfigSource) is also supported; make it delegate to the list method
        when(mockFactory.createConfigSource(any(ConfigSourceContext.class))).thenAnswer(invocation -> {
            ConfigSourceContext ctx = invocation.getArgument(0);
            // Return the first (and only) source from the list method
            return mockFactory.getConfigSources(ctx).get(0);
        });

        // ---- Act -----------------------------------------------------------
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(mockFactory);
        SmallRyeConfig config = builder.build();

        // ---- Assert ---------------------------------------------------------
        // The property supplied by the mock source must be visible through the config
        assertEquals("myValue", config.getValue("my.key", String.class));

        // The config must contain exactly one ConfigSource and it must be the mock we supplied
        boolean containsMock = config.getConfigSources().stream()
                .anyMatch(cs -> cs == mockSource);
        assertTrue("Config should contain the mock ConfigSource", containsMock);
        assertEquals("There should be exactly one ConfigSource", 1, config.getConfigSources().size());
    }
}
