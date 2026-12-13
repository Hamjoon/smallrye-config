package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_failOnMissingFile_1_SBDTest {

    @Test
    public void testFailOnMissingFile() throws Exception {
        // -----------------------------------------------------------------
        // 1. Loader that uses the default implementation (should return false)
        // -----------------------------------------------------------------
        AbstractLocationConfigSourceLoader defaultLoader = new AbstractLocationConfigSourceLoader() {
            @Override
            public List<ConfigSource> loadConfigSources(ConfigSourceContext context) {
                // No config sources needed for this test
                return Collections.emptyList();
            }
        };

        // Access the protected method via reflection
        Method failMethod = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("failOnMissingFile");
        failMethod.setAccessible(true);

        boolean defaultResult = (Boolean) failMethod.invoke(defaultLoader);
        assertFalse("The default implementation of failOnMissingFile() should return false", defaultResult);

        // -----------------------------------------------------------------
        // 2. Loader that overrides failOnMissingFile() to return true
        // -----------------------------------------------------------------
        AbstractLocationConfigSourceLoader overriddenLoader = new AbstractLocationConfigSourceLoader() {
            @Override
            public List<ConfigSource> loadConfigSources(ConfigSourceContext context) {
                return Collections.emptyList();
            }

            @Override
            protected boolean failOnMissingFile() {
                return true;
            }
        };

        boolean overriddenResult = (Boolean) failMethod.invoke(overriddenLoader);
        assertTrue("An overridden failOnMissingFile() that returns true should be reflected", overriddenResult);
    }
}
