package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_tryClassPath_7_STest {

    // Minimal concrete implementation of the abstract loader used for the test
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected ConfigSource loadConfigSource(InputStream is, int ordinal) {
            // The test does not care about the actual content – just return a dummy ConfigSource
            return new ConfigSource() {
                @Override
                public Map<String, String> getProperties() {
                    return Collections.emptyMap();
                }

                @Override
                public String getValue(String propertyName) {
                    return null;
                }

                @Override
                public String getName() {
                    return "test-config-source";
                }

                @Override
                public int getOrdinal() {
                    return ordinal;
                }
            };
        }

        @Override
        public String[] getFileExtensions() {
            return new String[] { "test" };
        }
    }

    @Test
    public void testTryClassPath() throws Exception {
        // Arrange – a URI that will be used to look up a resource on the class‑path
        URI uri = new URI("test.properties");
        int expectedOrdinal = 456;

        // Mock a ClassLoader that returns a single URL for the given resource name
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        URL mockUrl = Mockito.mock(URL.class);
        Enumeration<URL> resources = Collections.enumeration(Collections.singletonList(mockUrl));
        Mockito.when(mockClassLoader.getResources(uri.getPath())).thenReturn(resources);

        // Mock the URL to return a simple (empty) InputStream when opened
        InputStream emptyStream = new ByteArrayInputStream("".getBytes(StandardCharsets.UTF_8));
        Mockito.when(mockUrl.openStream()).thenReturn(emptyStream);

        // Act – invoke the protected method via a concrete subclass
        TestLoader loader = new TestLoader();
        List<ConfigSource> configSources = loader.tryClassPath(uri, expectedOrdinal, mockClassLoader);

        // Assert – we should obtain exactly one ConfigSource with the expected ordinal and name
        assertNotNull("Resulting list must not be null", configSources);
        assertEquals("Exactly one ConfigSource should be loaded", 1, configSources.size());

        ConfigSource cs = configSources.get(0);
        assertEquals("Ordinal must be propagated correctly", expectedOrdinal, cs.getOrdinal());
        assertEquals("ConfigSource name must match the dummy implementation", "test-config-source", cs.getName());
    }
}
