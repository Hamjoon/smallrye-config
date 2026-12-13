package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_loadConfigSources_4_STest {

    @Test
    public void testLoadConfigSources() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a dummy URL that will be returned by our custom ClassLoader
        final URL dummyUrl = new URL("file:/nonexistent.test");

        // custom ClassLoader that pretends the resource "myLocation.test" exists
        ClassLoader customCl = new ClassLoader(Thread.currentThread().getContextClassLoader()) {
            @Override
            public Enumeration<URL> getResources(String name) {
                if ("myLocation.test".equals(name)) {
                    return Collections.enumeration(Collections.singletonList(dummyUrl));
                }
                return Collections.emptyEnumeration();
            }
        };
        Thread.currentThread().setContextClassLoader(customCl);

        // concrete loader that records the parameters passed to loadConfigSource
        class TestLoader extends AbstractLocationConfigSourceLoader {
            private URL capturedUrl;
            private int capturedOrdinal;
            private final ConfigSource mockSource = Mockito.mock(ConfigSource.class);

            @Override
            protected Set<String> getFileExtensions() {
                // the loader will look for resources with this extension
                return Collections.singleton("test");
            }

            @Override
            protected ConfigSource loadConfigSource(URL url, int ordinal) {
                this.capturedUrl = url;
                this.capturedOrdinal = ordinal;
                return mockSource;
            }

            URL getCapturedUrl() {
                return capturedUrl;
            }

            int getCapturedOrdinal() {
                return capturedOrdinal;
            }

            ConfigSource getMockSource() {
                return mockSource;
            }
        }

        TestLoader loader = new TestLoader();

        // ----- act -----------------------------------------------------------
        List<ConfigSource> sources = loader.loadConfigSources(new String[]{"myLocation"}, 123);

        // ----- assert ---------------------------------------------------------
        assertNotNull("Result list must not be null", sources);
        assertEquals("Exactly one ConfigSource should be loaded", 1, sources.size());
        assertSame("The returned ConfigSource must be the mock created by the loader",
                loader.getMockSource(), sources.get(0));

        assertEquals("Ordinal must be forwarded unchanged", 123, loader.getCapturedOrdinal());
        assertEquals("URL passed to loadConfigSource must be the dummy URL",
                dummyUrl, loader.getCapturedUrl());
    }
}
