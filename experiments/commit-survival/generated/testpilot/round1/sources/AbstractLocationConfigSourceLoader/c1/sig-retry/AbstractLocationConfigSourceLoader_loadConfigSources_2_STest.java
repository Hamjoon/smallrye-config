package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link AbstractLocationConfigSourceLoader#loadConfigSources(String, int)}.
 */
public class AbstractLocationConfigSourceLoader_loadConfigSources_2_STest {

    @Test
    public void testLoadConfigSources() {
        // ------------------------------------------------------------
        // Arrange – create a mock ConfigSource and a concrete loader that
        // returns it when getConfigSources is invoked.
        // ------------------------------------------------------------
        final ConfigSource mockSource = Mockito.mock(ConfigSource.class);

        AbstractLocationConfigSourceLoader loader = new AbstractLocationConfigSourceLoader() {
            @Override
            protected List<ConfigSource> getConfigSources(String location, int ordinal) {
                // verify that the loader forwards the exact arguments it receives
                assertEquals("myLocation", location);
                assertEquals(123, ordinal);
                return Collections.singletonList(mockSource);
            }
        };

        // ------------------------------------------------------------
        // Act – call the protected method (accessible because the test is
        // in the same package) with a normal location.
        // ------------------------------------------------------------
        List<ConfigSource> result = loader.loadConfigSources("myLocation", 123);

        // ------------------------------------------------------------
        // Assert – the returned list should contain exactly the mock source.
        // ------------------------------------------------------------
        assertThat(result, Matchers.contains(mockSource));

        // ------------------------------------------------------------
        // Additional check – a null location should result in an empty list.
        // ------------------------------------------------------------
        List<ConfigSource> nullResult = loader.loadConfigSources(null, 0);
        assertTrue("Result should be empty when location is null", nullResult.isEmpty());
    }
}
