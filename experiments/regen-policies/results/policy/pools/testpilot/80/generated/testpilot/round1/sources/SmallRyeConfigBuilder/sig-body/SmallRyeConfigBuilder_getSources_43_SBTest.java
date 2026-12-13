package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfigBuilder#getSources()}.
 */
public class SmallRyeConfigBuilder_getSources_43_SBTest {

    @Test
    public void testGetSources() {
        // Arrange: create a builder and a mock ConfigSource
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);

        // Act: add the mock source to the builder and retrieve the list
        builder.withSources(mockSource);
        List<ConfigSource> sources = builder.getSources();

        // Assert: the list contains exactly the mock source we added
        assertNotNull("The sources list should not be null", sources);
        assertThat("The sources list should contain the added ConfigSource",
                sources, contains(mockSource));
        assertEquals("The sources list should contain exactly one element", 1, sources.size());
    }
}
