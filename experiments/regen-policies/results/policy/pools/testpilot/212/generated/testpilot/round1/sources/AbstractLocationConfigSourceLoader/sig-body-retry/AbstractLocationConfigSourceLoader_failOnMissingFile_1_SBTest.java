package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;

import static org.junit.Assert.assertFalse;

/**
 * Tests the {@code failOnMissingFile()} method of {@link AbstractLocationConfigSourceLoader}.
 */
public class AbstractLocationConfigSourceLoader_failOnMissingFile_1_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractLocationConfigSourceLoader}
     * that provides the abstract methods with dummy behaviour.
     */
    private static class DummyLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected Iterable<ConfigSource> loadConfigSources(String location) {
            // No config sources are loaded for the purpose of this test.
            return Collections.emptyList();
        }

        @Override
        protected String[] getFileExtensions() {
            // No file extensions are needed for the test.
            return new String[0];
        }
    }

    @Test
    public void testFailOnMissingFile() throws Exception {
        // Arrange: create a concrete instance of the abstract loader.
        AbstractLocationConfigSourceLoader loader = new DummyLoader();

        // Act: invoke the protected method via reflection.
        Method failOnMissingFileMethod = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("failOnMissingFile");
        failOnMissingFileMethod.setAccessible(true);
        boolean result = (Boolean) failOnMissingFileMethod.invoke(loader);

        // Assert: the default implementation should return false.
        assertFalse("failOnMissingFile() should return false by default", result);
    }
}
