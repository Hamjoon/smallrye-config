package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.net.URI;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_fallbackToUnknownProtocol_9_STest {

    // Concrete subclass exposing the protected method for testing
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        List<ConfigSource> callFallback(URI uri, int ordinal, ClassLoader classLoader) {
            return fallbackToUnknownProtocol(uri, ordinal, classLoader);
        }
    }

    @Test
    public void testFallbackToUnknownProtocol() throws Exception {
        TestLoader loader = new TestLoader();

        // Use a URI with a scheme that is not recognised by the loader
        URI unknownUri = new URI("unknown://some/path");

        // Invoke the method under test
        List<ConfigSource> result = loader.callFallback(unknownUri, 123, getClass().getClassLoader());

        // The contract for an unknown protocol is to return an empty list (no ConfigSource)
        assertNotNull("Result list must not be null", result);
        assertTrue("Result list should be empty for an unknown protocol", result.isEmpty());
    }
}
