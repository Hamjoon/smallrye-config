package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link AbstractLocationConfigSourceLoader#tryHttpResource(URI, int)}.
 */
public class AbstractLocationConfigSourceLoader_tryHttpResource_10_SBTest {

    /**
     * A concrete loader that overrides the protected helper methods so that we can
     * control their behaviour without touching the production code.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected boolean validExtension(String path) {
            // Only treat ".properties" files as valid for the purpose of the test
            return path != null && path.endsWith(".properties");
        }

        @Override
        protected ConfigSource addConfigSource(URI uri, int ordinal, List<ConfigSource> configSources) {
            // Return a mock ConfigSource that reports the supplied ordinal
            ConfigSource cs = Mockito.mock(ConfigSource.class);
            Mockito.when(cs.getOrdinal()).thenReturn(ordinal);
            Mockito.when(cs.getName()).thenReturn("main-" + uri);
            return cs;
        }

        @Override
        protected List<ConfigSource> tryProfiles(URI uri, ConfigSource mainSource) {
            // Return a single mock profile ConfigSource
            ConfigSource profile = Mockito.mock(ConfigSource.class);
            Mockito.when(profile.getName()).thenReturn("profile-" + uri);
            return Collections.singletonList(profile);
        }

        // The abstract method that the superclass requires.
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // Return a mock ConfigSource similar to addConfigSource but based on URL.
            ConfigSource cs = Mockito.mock(ConfigSource.class);
            Mockito.when(cs.getOrdinal()).thenReturn(ordinal);
            Mockito.when(cs.getName()).thenReturn("main-" + url);
            return cs;
        }
    }

    @Test
    public void testTryHttpResource() throws Exception {
        TestLoader loader = new TestLoader();
        int ordinal = 123;

        // --------------------------------------------------------------------
        // 1. Valid extension – we expect the main source + one profile source
        // --------------------------------------------------------------------
        URI validUri = new URI("http://example.com/application.properties");
        List<ConfigSource> validResult = loader.tryHttpResource(validUri, ordinal);

        // The loader should have added the main source and the profile source
        assertThat(validResult, Matchers.hasSize(2));

        ConfigSource mainSource = validResult.get(0);
        ConfigSource profileSource = validResult.get(1);

        // Verify that the main source reports the correct ordinal
        assertEquals(ordinal, mainSource.getOrdinal());
        assertThat(mainSource.getName(), Matchers.containsString("main-"));

        // Verify that a profile source is present
        assertNotNull(profileSource);
        assertThat(profileSource.getName(), Matchers.containsString("profile-"));

        // --------------------------------------------------------------------
        // 2. Invalid extension – we expect an empty list
        // --------------------------------------------------------------------
        URI invalidUri = new URI("http://example.com/application.txt");
        List<ConfigSource> invalidResult = loader.tryHttpResource(invalidUri, ordinal);

        assertTrue("Result should be empty for an unsupported file extension", invalidResult.isEmpty());
    }
}
