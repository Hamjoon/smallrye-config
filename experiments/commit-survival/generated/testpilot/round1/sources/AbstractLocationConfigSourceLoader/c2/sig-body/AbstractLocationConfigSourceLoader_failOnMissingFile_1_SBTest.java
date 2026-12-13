package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.List;
import java.util.Set;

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
            public List<ConfigSource> loadConfigSources(ClassLoader classLoader) {
                // No config sources needed for this test.
                return Collections.emptyList();
            }

            @Override
            public List<ConfigSource> loadConfigSources(ClassLoader classLoader, Set<String> locations) {
                // No config sources needed for this test.
                return Collections.emptyList();
            }
        };

        // The default implementation should return false.
        assertFalse("failOnMissingFile() should return false by default", loader.failOnMissingFile());
    }
}
