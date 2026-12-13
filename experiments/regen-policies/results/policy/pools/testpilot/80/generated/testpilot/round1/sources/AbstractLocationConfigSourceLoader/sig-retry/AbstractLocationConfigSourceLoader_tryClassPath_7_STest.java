package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_tryClassPath_7_STest {

    /**
     * Tests that {@code AbstractLocationConfigSourceLoader#tryClassPath(URI,int,ClassLoader)}
     * correctly discovers a resource on the class‑path, creates a {@link ConfigSource}
     * for it and returns it with the supplied ordinal.
     */
    @Test
    public void testTryClassPath() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a temporary file that will act as a class‑path resource
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("dummyKey=dummyValue");
        }
        URL resourceUrl = tempFile.toURI().toURL();

        // --------------------------------------------------------------
        // 2. Mock a ClassLoader that returns the URL for the expected name
        // --------------------------------------------------------------
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        // The loader expects the plain resource name (no leading slash)
        String expectedResourceName = "test.properties";
        Mockito.when(mockClassLoader.getResources(expectedResourceName))
                .thenReturn(Collections.enumeration(Collections.singletonList(resourceUrl)));

        // --------------------------------------------------------------
        // 3. Create a concrete loader that can be exercised
        // --------------------------------------------------------------
        class TestLoader extends AbstractLocationConfigSourceLoader {

            @Override
            protected String getExtension() {
                return "properties";
            }

            @Override
            protected ConfigSource createConfigSource(URI uri, int ordinal, InputStream is) {
                // Very small ConfigSource implementation – we only need name & ordinal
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
                        return uri.toString();
                    }

                    @Override
                    public int getOrdinal() {
                        return ordinal;
                    }

                    @Override
                    public Set<String> getPropertyNames() {
                        return Collections.emptySet();
                    }
                };
            }

            /**
             * The abstract {@code AbstractLocationConfigSourceLoader} also requires an implementation of
             * {@code loadConfigSource(URL,int)}.  For the purpose of the test we simply open the URL
             * as a stream and delegate to {@link #createConfigSource(URI,int,InputStream)}.
             */
            @Override
            protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
                try (InputStream is = url.openStream()) {
                    return createConfigSource(url.toURI(), ordinal, is);
                }
            }

            // Expose the protected method for the test
            public List<ConfigSource> invokeTryClassPath(URI uri, int ordinal, ClassLoader cl) {
                return super.tryClassPath(uri, ordinal, cl);
            }
        }

        TestLoader loader = new TestLoader();

        // --------------------------------------------------------------
        // 4. Invoke the method under test
        // --------------------------------------------------------------
        URI uri = URI.create("classpath:test.properties");
        int expectedOrdinal = 123;
        List<ConfigSource> result = loader.invokeTryClassPath(uri, expectedOrdinal, mockClassLoader);

        // --------------------------------------------------------------
        // 5. Verify the outcome
        // --------------------------------------------------------------
        assertNotNull("Result list must not be null", result);
        assertEquals("Exactly one ConfigSource should be discovered", 1, result.size());

        ConfigSource cs = result.get(0);
        assertEquals("ConfigSource must carry the supplied ordinal", expectedOrdinal, cs.getOrdinal());
        assertEquals("ConfigSource name must be the URI string", uri.toString(), cs.getName());

        // Ensure no unexpected interactions with the mock
        Mockito.verify(mockClassLoader).getResources(expectedResourceName);
        Mockito.verifyNoMoreInteractions(mockClassLoader);
    }
}
