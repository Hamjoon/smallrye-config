package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.io.Reader;
import java.net.URI;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_tryHttpResource_10_STest {

    /**
     * Verifies that {@code tryHttpResource} returns an empty list when the supplied URI
     * does not use the {@code http} or {@code https} scheme. The method is protected,
     * therefore a concrete subclass is created solely for the purpose of invoking it.
     */
    @Test
    public void testTryHttpResource() {
        // a non‑http URI – the loader should ignore it and return an empty list
        URI nonHttpUri = URI.create("file:/tmp/config.properties");

        // concrete loader that satisfies the abstract contract but does not alter behaviour
        AbstractLocationConfigSourceLoader loader = new AbstractLocationConfigSourceLoader() {
            @Override
            protected String getFileExtension() {
                return "";
            }

            @Override
            protected ConfigSource createConfigSource(Reader reader, int ordinal) {
                // not used in this test
                return null;
            }
        };

        List<ConfigSource> result = loader.tryHttpResource(nonHttpUri, 123);
        assertNotNull("Result list must never be null", result);
        assertTrue("Result list must be empty for a non‑http URI", result.isEmpty());
    }
}
