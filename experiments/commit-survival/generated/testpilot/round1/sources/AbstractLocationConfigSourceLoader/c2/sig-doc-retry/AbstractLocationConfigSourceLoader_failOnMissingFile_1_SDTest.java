package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.net.URL;
import org.eclipse.microprofile.config.spi.ConfigSource;

/**
 * Tests the {@code failOnMissingFile()} method of {@link AbstractLocationConfigSourceLoader}.
 * The method is {@code protected}, so we invoke it via reflection on an anonymous concrete
 * subclass of the abstract class.
 */
public class AbstractLocationConfigSourceLoader_failOnMissingFile_1_SDTest {

    @Test
    public void testFailOnMissingFile() throws Exception {
        // Create a minimal concrete subclass – the abstract method {@code loadConfigSource}
        // is not relevant for this test, so we provide a dummy implementation.
        AbstractLocationConfigSourceLoader loader = new AbstractLocationConfigSourceLoader() {
            @Override
            public ConfigSource loadConfigSource(URL url, int ordinal) {
                // Dummy implementation – not used in this test.
                return null;
            }
        };

        // Access the protected method via reflection.
        Method failOnMissingFileMethod = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("failOnMissingFile");
        failOnMissingFileMethod.setAccessible(true);

        // Invoke and verify the default behaviour (should be false).
        boolean result = (boolean) failOnMissingFileMethod.invoke(loader);
        assertFalse("By default failOnMissingFile() should return false", result);
    }
}
