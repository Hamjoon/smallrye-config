package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_tryHttpResource_10_SBTest {

    // Simple concrete subclass that lets us control the protected behaviour
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        boolean extensionValid;
        ConfigSource mainSource;
        List<ConfigSource> profileSources = new ArrayList<>();

        @Override
        protected boolean validExtension(String path) {
            return extensionValid;
        }

        @Override
        protected ConfigSource addConfigSource(URI uri, int ordinal, List<ConfigSource> configSources) {
            // mimic the real implementation by adding the source to the supplied list
            configSources.add(mainSource);
            return mainSource;
        }

        @Override
        protected List<ConfigSource> tryProfiles(URI uri, ConfigSource mainSource) {
            return profileSources;
        }
    }

    @Test
    public void testTryHttpResource() throws Exception {
        // ---------- case 1: valid extension, expect main + profiles ----------
        TestLoader loader = new TestLoader();
        loader.extensionValid = true;
        loader.mainSource = Mockito.mock(ConfigSource.class);
        ConfigSource profile1 = Mockito.mock(ConfigSource.class);
        ConfigSource profile2 = Mockito.mock(ConfigSource.class);
        loader.profileSources = new ArrayList<>();
        Collections.addAll(loader.profileSources, profile1, profile2);

        URI uri = new URI("http://example.com/config.properties");
        List<ConfigSource> result = loader.tryHttpResource(uri, 123);

        // we should get the main source plus the two profile sources
        assertEquals("Expected three config sources (main + 2 profiles)", 3, result.size());
        assertTrue("Result should contain the main source", result.contains(loader.mainSource));
        assertTrue("Result should contain profile1", result.contains(profile1));
        assertTrue("Result should contain profile2", result.contains(profile2));

        // ---------- case 2: invalid extension, expect empty list ----------
        loader.extensionValid = false;
        // reset profile list to ensure it would not be used even if called
        loader.profileSources.clear();

        List<ConfigSource> emptyResult = loader.tryHttpResource(uri, 123);
        assertTrue("Result should be empty when extension is invalid", emptyResult.isEmpty());
    }
}
