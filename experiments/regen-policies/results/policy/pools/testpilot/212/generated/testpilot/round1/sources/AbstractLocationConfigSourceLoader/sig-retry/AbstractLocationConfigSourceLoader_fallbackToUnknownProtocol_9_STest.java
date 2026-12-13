package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_fallbackToUnknownProtocol_9_STest {

    /**
     * Concrete subclass that simply delegates to the protected {@code fallbackToUnknownProtocol}
     * method so that we can invoke it from the test.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        // The abstract methods required by {@code AbstractLocationConfigSourceLoader}
        // are not used by the {@code fallbackToUnknownProtocol} implementation, so we can
        // provide trivial implementations.

        @Override
        protected String getFileExtension() {
            return ""; // not relevant for this test
        }

        // The real abstract method in AbstractLocationConfigSourceLoader expects a URL and an ordinal.
        // It is not used in the fallback path we are testing, so we return null.
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            return null;
        }

        // Expose the protected method as public for the test
        public List<ConfigSource> invokeFallback(URI uri, int ordinal, ClassLoader classLoader) {
            return super.fallbackToUnknownProtocol(uri, ordinal, classLoader);
        }
    }

    @Test
    public void testFallbackToUnknownProtocol() throws Exception {
        // Arrange: a URI with a scheme that the loader does not recognise
        URI unknownUri = new URI("unknown://some/path");
        int ordinal = 100;
        ClassLoader dummyClassLoader = getClass().getClassLoader(); // any class loader – it will not find the resource

        TestLoader loader = new TestLoader();

        // Act: invoke the fallback logic
        List<ConfigSource> result = loader.invokeFallback(unknownUri, ordinal, dummyClassLoader);

        // Assert: the fallback should return an empty list (no ConfigSource could be loaded)
        assertNotNull("Result list must not be null", result);
        assertTrue("Result list should be empty for an unknown protocol", result.isEmpty());
    }
}
