package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link AbstractLocationConfigSourceLoader#tryHttpResource(URI, int)}.
 * The test uses a concrete subclass that overrides the protected helper methods
 * to provide deterministic behaviour.
 */
public class AbstractLocationConfigSourceLoader_tryHttpResource_10_SBTest {

    /**
     * A minimal concrete loader that:
     * <ul>
     *   <li>accepts only ".properties" files as a valid extension,</li>
     *   <li>creates a dummy {@link ConfigSource} as the main source,</li>
     *   <li>returns a single dummy profile source when {@code tryProfiles} is invoked.</li>
     * </ul>
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected boolean validExtension(String path) {
            // Only ".properties" is considered a valid extension for this test.
            return path != null && path.endsWith(".properties");
        }

        @Override
        protected ConfigSource addConfigSource(URI uri, int ordinal, List<ConfigSource> configSources) {
            // Return a simple mock ConfigSource; its behaviour is irrelevant for the test.
            return new ConfigSource() {
                @Override
                public String getName() {
                    return "main-" + uri;
                }

                @Override
                public int getOrdinal() {
                    return ordinal;
                }

                @Override
                public Map<String, String> getProperties() {
                    return Collections.emptyMap();
                }
            };
        }

        @Override
        protected List<ConfigSource> tryProfiles(URI uri, ConfigSource mainSource) {
            // Return a single dummy profile source.
            ConfigSource profile = new ConfigSource() {
                @Override
                public String getName() {
                    return "profile-" + uri;
                }

                @Override
                public int getOrdinal() {
                    return mainSource.getOrdinal() + 1;
                }

                @Override
                public Map<String, String> getProperties() {
                    return Collections.emptyMap();
                }
            };
            return Collections.singletonList(profile);
        }
    }

    @Test
    public void testTryHttpResource() throws Exception {
        TestLoader loader = new TestLoader();

        // 1️⃣ URI with a valid extension – should yield the main source + one profile source.
        URI validUri = new URI("http://example.com/config.properties");
        List<ConfigSource> validResult = loader.tryHttpResource(validUri, 100);
        assertEquals("When the extension is valid we expect two ConfigSources (main + profile)",
                2, validResult.size());

        // 2️⃣ URI with an invalid extension – should yield an empty list.
        URI invalidUri = new URI("http://example.com/config.txt");
        List<ConfigSource> invalidResult = loader.tryHttpResource(invalidUri, 100);
        assertTrue("When the extension is invalid we expect no ConfigSources", invalidResult.isEmpty());
    }
}
