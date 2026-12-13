package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

/**
 * Tests the {@code failOnMissingFile()} method of {@link AbstractLocationConfigSourceLoader}.
 * The method is {@code protected}, so we invoke it via reflection on an anonymous concrete
 * subclass of the abstract class.
 */
public class AbstractLocationConfigSourceLoader_failOnMissingFile_1_SDTest {

    @Test
    public void testFailOnMissingFile() throws Exception {
        // Create a minimal concrete subclass – the abstract method {@code loadConfigSources}
        // is not relevant for this test.
        AbstractLocationConfigSourceLoader loader = new AbstractLocationConfigSourceLoader() {
            @Override
            public List<ConfigSource> loadConfigSources(ConfigSourceContext context) {
                return Collections.emptyList();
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
