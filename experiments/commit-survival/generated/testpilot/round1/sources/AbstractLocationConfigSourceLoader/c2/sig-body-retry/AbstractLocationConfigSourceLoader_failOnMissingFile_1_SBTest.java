package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.net.URL;
import org.eclipse.microprofile.config.spi.ConfigSource;

/**
 * Tests the default behaviour of {@link AbstractLocationConfigSourceLoader#failOnMissingFile()}.
 * The method is {@code protected}, but because this test resides in the same package
 * it can be accessed directly.
 */
public class AbstractLocationConfigSourceLoader_failOnMissingFile_1_SBTest {

    @Test
    public void testFailOnMissingFile() {
        // Create a minimal concrete subclass of the abstract loader.
        AbstractLocationConfigSourceLoader loader = new AbstractLocationConfigSourceLoader() {
            @Override
            public ConfigSource loadConfigSource(URL url, int ordinal) {
                // No ConfigSource needed for this test.
                return null;
            }
        };

        // The default implementation should return false.
        assertFalse("failOnMissingFile() should return false by default", loader.failOnMissingFile());
    }
}
