package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfigBuilder#getSources()}.
 */
public class SmallRyeConfigBuilder_getSources_43_SBTest {

    @Test
    public void testGetSources() {
        // Create a builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Create a mock ConfigSource
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        Mockito.when(mockSource.getName()).thenReturn("mockSource");
        Mockito.when(mockSource.getOrdinal()).thenReturn(100);
        Mockito.when(mockSource.getProperties()).thenReturn(java.util.Collections.emptyMap());

        // Add the mock source to the builder
        builder.addConfigSource(mockSource);

        // Retrieve the list of sources
        List<ConfigSource> sources = builder.getSources();

        // Verify the list is not null and contains exactly the mock we added
        assertNotNull("The sources list should not be null", sources);
        assertThat("The sources list should contain the mock ConfigSource",
                sources, Matchers.hasItem(mockSource));
        assertEquals("The sources list should contain exactly one ConfigSource", 1, sources.size());
    }
}
