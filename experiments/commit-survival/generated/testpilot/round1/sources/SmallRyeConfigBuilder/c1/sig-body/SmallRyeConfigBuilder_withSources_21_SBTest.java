package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.junit.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class SmallRyeConfigBuilder_withSources_21_SBTest {

    @Test
    public void testWithSources() {
        // ----- arrange -------------------------------------------------------
        // Mock two ConfigSourceFactory instances
        ConfigSourceFactory factory1 = mock(ConfigSourceFactory.class);
        ConfigSourceFactory factory2 = mock(ConfigSourceFactory.class);

        // Mock the ConfigSource objects that the factories will produce
        ConfigSource source1 = mock(ConfigSource.class);
        ConfigSource source2 = mock(ConfigSource.class);

        when(source1.getName()).thenReturn("mock-source-1");
        when(source1.getOrdinal()).thenReturn(100);
        when(source1.getProperties()).thenReturn(Collections.emptyMap());

        when(source2.getName()).thenReturn("mock-source-2");
        when(source2.getOrdinal()).thenReturn(200);
        when(source2.getProperties()).thenReturn(Collections.emptyMap());

        // Make the factories return the mocked ConfigSource objects
        when(factory1.getConfigSource(any(ClassLoader.class), any(ConfigSourceContext.class)))
                .thenReturn(source1);
        when(factory2.getConfigSource(any(ClassLoader.class), any(ConfigSourceContext.class)))
                .thenReturn(source2);

        // ----- act -----------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(factory1, factory2)
                .build();

        // ----- assert ---------------------------------------------------------
        // Collect the names of the config sources present in the built config
        List<String> sourceNames = StreamSupport.stream(config.getConfigSources().spliterator(), false)
                .map(ConfigSource::getName)
                .collect(Collectors.toList());

        // Both mocked source names must be present
        assertThat(sourceNames, containsInAnyOrder("mock-source-1", "mock-source-2"));

        // Verify that each factory was asked exactly once for a ConfigSource
        verify(factory1, times(1)).getConfigSource(any(ClassLoader.class), any(ConfigSourceContext.class));
        verify(factory2, times(1)).getConfigSource(any(ClassLoader.class), any(ConfigSourceContext.class));
    }
}
