package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getSources_43_STest {

    @Test
    public void testGetSources() {
        // Create a builder without any default or discovered sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Mock a ConfigSource
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        Mockito.when(mockSource.getName()).thenReturn("mock-source");
        Mockito.when(mockSource.getOrdinal()).thenReturn(100);
        Mockito.when(mockSource.getProperties()).thenReturn(Collections.emptyMap());

        // Add the mocked source to the builder
        builder.addConfigSource(mockSource);

        // Retrieve the list of sources
        List<ConfigSource> sources = builder.getSources();

        // Verify that the list contains exactly the mocked source we added
        assertNotNull("The sources list should not be null", sources);
        assertEquals("There should be exactly one source", 1, sources.size());
        assertThat("The source list should contain the mock source", sources, contains(mockSource));
    }
}
