package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Collections;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.ConfigSource;

/**
 * Tests the protected {@code failOnMissingFile()} method of {@link AbstractLocationConfigSourceLoader}.
 * The method is accessed via reflection because it is protected.
 */
public class AbstractLocationConfigSourceLoader_failOnMissingFile_1_STest {

    @Test
    public void testFailOnMissingFile() {
        // Create a minimal concrete subclass of the abstract loader.
        AbstractLocationConfigSourceLoader loader = new AbstractLocationConfigSourceLoader() {
            @Override
            public Collection<ConfigSource> loadConfigSources(ConfigSourceContext context) {
                // No actual loading needed for this test.
                return Collections.emptyList();
            }
        };

        // Invoke the protected method using reflection.
        boolean failOnMissing;
        try {
            Method method = AbstractLocationConfigSourceLoader.class
                    .getDeclaredMethod("failOnMissingFile");
            method.setAccessible(true);
            failOnMissing = (boolean) method.invoke(loader);
        } catch (Exception e) {
            fail("Unable to invoke failOnMissingFile via reflection: " + e);
            return; // unreachable, but keeps the compiler happy
        }

        // By default SmallRye Config does *not* fail when a file is missing,
        // so the expected value is false.
        assertFalse("failOnMissingFile() should return false by default", failOnMissing);
    }
}
