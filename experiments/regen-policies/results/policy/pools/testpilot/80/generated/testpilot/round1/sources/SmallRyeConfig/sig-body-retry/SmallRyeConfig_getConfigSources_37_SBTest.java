package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfig#getConfigSources()}.
 */
public class SmallRyeConfig_getConfigSources_37_SBTest {

    @Test
    public void testGetConfigSources() {
        // Create a mock ConfigSource with a distinctive name.
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        Mockito.when(mockSource.getName()).thenReturn("myMockSource");
        Mockito.when(mockSource.getOrdinal()).thenReturn(500);
        Mockito.when(mockSource.getProperties()).thenReturn(Collections.emptyMap());

        // Build a SmallRyeConfig that includes only the mock source.
        // By not calling addDefaultSources() or addDiscoveredSources(),
        // the builder will only contain the sources we explicitly add.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(mockSource)
                .build();

        // Retrieve the iterable of ConfigSource objects.
        Iterable<ConfigSource> iterable = config.getConfigSources();

        // Convert to a List for easier assertions.
        List<ConfigSource> sources = new ArrayList<>();
        iterable.forEach(sources::add);

        // Basic sanity checks.
        assertFalse("Config sources should not be empty", sources.isEmpty());

        // Verify that our mock source is present in the returned collection.
        boolean found = sources.stream()
                .anyMatch(cs -> "myMockSource".equals(cs.getName()));
        assertTrue("The mock ConfigSource should be present in getConfigSources()", found);
    }
}
