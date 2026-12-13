package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;

/**
 * Tests for {@link AbstractLocationConfigSourceLoader#failOnMissingFile()}.
 */
public class AbstractLocationConfigSourceLoader_failOnMissingFile_1_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractLocationConfigSourceLoader}
     * required to instantiate the abstract class.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        public Iterable<ConfigSource> loadConfigSources(ConfigSourceFactoryContext context) {
            // No config sources are needed for this test.
            return Collections.emptyList();
        }
    }

    @Test
    public void testFailOnMissingFile() {
        TestLoader loader = new TestLoader();
        // The default implementation returns false.
        assertFalse("failOnMissingFile() should return false by default", loader.failOnMissingFile());
    }
}

/**
 * Stub for {@code ConfigSource} when the real type is not present on the test classpath.
 */
interface ConfigSource {
}

/**
 * Stub for {@code ConfigSourceFactoryContext} when the real type is not present on the test classpath.
 */
class ConfigSourceFactoryContext {
}
