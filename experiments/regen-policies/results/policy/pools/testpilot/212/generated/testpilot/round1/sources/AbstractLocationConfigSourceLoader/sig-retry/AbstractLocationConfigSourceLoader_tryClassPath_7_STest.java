package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_tryClassPath_7_STest {

    // a very small ConfigSource implementation used only for the test
    private static class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        DummyConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return new HashMap<>();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getValue(String propertyName, String defaultValue) {
            return defaultValue;
        }
    }

    // concrete loader that delegates to DummyConfigSource
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // the name of the ConfigSource will be the URL string – this makes it easy to assert
            return new DummyConfigSource(url.toString(), ordinal);
        }
    }

    @Test
    public void testTryClassPath() throws Exception {
        // ------------------------------------------------------------
        // Arrange – a mock ClassLoader that pretends to have one resource
        // ------------------------------------------------------------
        ClassLoader mockCl = Mockito.mock(ClassLoader.class);

        // create a temporary file that will act as the class‑path resource
        File tempFile = File.createTempFile("smallrye-config-test", ".txt");
        tempFile.deleteOnExit();
        URL resourceUrl = tempFile.toURI().toURL();

        // the name that AbstractLocationConfigSourceLoader will ask the ClassLoader for
        // (the path part of the URI, without the leading slash)
        String resourceName = "myresource";

        // stub getResources to return an enumeration containing our single URL
        Enumeration<URL> enumeration = Collections.enumeration(Collections.singleton(resourceUrl));
        Mockito.when(mockCl.getResources(resourceName)).thenReturn(enumeration);

        // ------------------------------------------------------------
        // Act – invoke the protected method via a concrete subclass
        // ------------------------------------------------------------
        URI uri = new URI("classpath:/" + resourceName);
        int expectedOrdinal = 42;

        TestLoader loader = new TestLoader();
        List<ConfigSource> sources = loader.tryClassPath(uri, expectedOrdinal, mockCl);

        // ------------------------------------------------------------
        // Assert – we should get exactly one ConfigSource with the right data
        // ------------------------------------------------------------
        assertNotNull("Result list must not be null", sources);
        assertEquals("Exactly one ConfigSource should be returned", 1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("ConfigSource name must match the URL string", resourceUrl.toString(), cs.getName());
        assertEquals("ConfigSource ordinal must be the one supplied to tryClassPath", expectedOrdinal, cs.getOrdinal());
    }
}
