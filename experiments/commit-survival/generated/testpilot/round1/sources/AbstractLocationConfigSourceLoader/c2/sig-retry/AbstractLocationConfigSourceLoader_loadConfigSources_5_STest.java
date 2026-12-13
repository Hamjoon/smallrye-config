package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.eclipse.microprofile.config.spi.ConfigSource;

import java.util.List;

/**
 * Tests the protected {@code loadConfigSources} method of {@link AbstractLocationConfigSourceLoader}.
 */
public class AbstractLocationConfigSourceLoader_loadConfigSources_5_STest {

    /**
     * A minimal concrete implementation of {@link AbstractLocationConfigSourceLoader}
     * that creates a mock {@link ConfigSource} for each supplied location.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String getFileExtension() {
            // not used by the test – just a dummy value
            return "test";
        }

        @Override
        protected ConfigSource loadConfigSource(String location, int ordinal, ClassLoader classLoader) {
            // Create a mock ConfigSource that returns the supplied location and ordinal
            ConfigSource cs = Mockito.mock(ConfigSource.class);
            Mockito.when(cs.getName()).thenReturn(location);
            Mockito.when(cs.getOrdinal()).thenReturn(ordinal);
            return cs;
        }
    }

    @Test
    public void testLoadConfigSources() {
        // Arrange
        TestLoader loader = new TestLoader();
        String[] locations = new String[] { "first-location", "second-location" };
        int expectedOrdinal = 42;
        ClassLoader cl = this.getClass().getClassLoader();

        // Act
        List<ConfigSource> sources = loader.loadConfigSources(locations, expectedOrdinal, cl);

        // Assert – we should get a ConfigSource for each location
        assertThat(sources, Matchers.hasSize(locations.length));

        // Verify that each ConfigSource reports the correct name and ordinal
        for (int i = 0; i < locations.length; i++) {
            ConfigSource cs = sources.get(i);
            assertThat(cs.getName(), Matchers.equalTo(locations[i]));
            assertThat(cs.getOrdinal(), Matchers.equalTo(expectedOrdinal));
        }

        // Also verify that a null locations array yields an empty list (edge‑case)
        List<ConfigSource> empty = loader.loadConfigSources(null, expectedOrdinal, cl);
        assertThat(empty, Matchers.empty());
    }
}
