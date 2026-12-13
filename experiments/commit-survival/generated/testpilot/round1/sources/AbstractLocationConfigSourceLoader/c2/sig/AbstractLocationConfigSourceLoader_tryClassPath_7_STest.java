package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config.ConfigSource;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.List;
import java.util.Arrays;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_tryClassPath_7_STest {

    /**
     * Concrete loader that simply returns a mock {@link ConfigSource}
     * whose name is the string representation of the supplied {@link URI}.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected ConfigSource loadConfigSource(URI uri, int ordinal) {
            ConfigSource cs = Mockito.mock(ConfigSource.class);
            Mockito.when(cs.getName()).thenReturn(uri.toString());
            Mockito.when(cs.getOrdinal()).thenReturn(ordinal);
            // the properties map is not used in this test
            Mockito.when(cs.getProperties()).thenReturn(Collections.emptyMap());
            return cs;
        }

        // expose the protected method for the test
        List<ConfigSource> invokeTryClassPath(URI uri, int ordinal, ClassLoader cl) {
            return super.tryClassPath(uri, ordinal, cl);
        }
    }

    @Test
    public void testTryClassPath() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a temporary file that will act as a class‑path resource
        // ------------------------------------------------------------
        File temp = File.createTempFile("config", ".properties");
        temp.deleteOnExit();
        URL resourceUrl = temp.toURI().toURL();

        // ------------------------------------------------------------
        // 2. Mock a ClassLoader that returns the URL for a given path
        // ------------------------------------------------------------
        ClassLoader mockCl = Mockito.mock(ClassLoader.class);
        // the loader expects the *path* part of the URI (no scheme)
        String resourcePath = "my/config.properties";
        Mockito.when(mockCl.getResources(resourcePath))
               .thenReturn(Collections.enumeration(Arrays.asList(resourceUrl)));

        // ------------------------------------------------------------
        // 3. Build the URI that the loader will receive (scheme = classpath)
        // ------------------------------------------------------------
        URI uri = new URI("classpath:" + resourcePath);

        // ------------------------------------------------------------
        // 4. Invoke the method under test
        // ------------------------------------------------------------
        TestLoader loader = new TestLoader();
        List<ConfigSource> sources = loader.invokeTryClassPath(uri, 123, mockCl);

        // ------------------------------------------------------------
        // 5. Verify the result
        // ------------------------------------------------------------
        assertNotNull("Result list must not be null", sources);
        assertEquals("Exactly one ConfigSource should be produced", 1, sources.size());

        ConfigSource cs = sources.get(0);
        // The loader forwards the URL (converted to URI) to loadConfigSource,
        // therefore the name we set in the mock equals the URL's URI string.
        assertEquals("ConfigSource name must match the resource URI",
                resourceUrl.toURI().toString(), cs.getName());
        assertEquals("Ordinal must be propagated unchanged", 123, cs.getOrdinal());
    }
}
