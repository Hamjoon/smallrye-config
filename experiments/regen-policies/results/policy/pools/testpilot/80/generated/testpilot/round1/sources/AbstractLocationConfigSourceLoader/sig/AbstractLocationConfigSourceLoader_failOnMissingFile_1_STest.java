package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Optional;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractLocationConfigSourceLoader#failOnMissingFile()}.
 */
public class AbstractLocationConfigSourceLoader_failOnMissingFile_1_STest {

    /**
     * Verifies that {@code failOnMissingFile()} returns {@code true} when the
     * {@code smallrye.config.fail-on-missing-location} property is set to {@code true},
     * and {@code false} when the property is absent (default behaviour).
     */
    @Test
    public void testFailOnMissingFile() {
        // ----- case 1: property set to true -----
        Config configTrue = Mockito.mock(Config.class);
        Mockito.when(configTrue.getOptionalValue(
                Mockito.eq("smallrye.config.fail-on-missing-location"),
                Mockito.eq(Boolean.class)))
                .thenReturn(Optional.of(Boolean.TRUE));

        TestLoader loaderTrue = new TestLoader(configTrue);
        assertTrue("failOnMissingFile() should return true when the property is true",
                loaderTrue.failOnMissingFile());

        // ----- case 2: property not set (default false) -----
        Config configDefault = Mockito.mock(Config.class);
        Mockito.when(configDefault.getOptionalValue(
                Mockito.eq("smallrye.config.fail-on-missing-location"),
                Mockito.eq(Boolean.class)))
                .thenReturn(Optional.empty());

        TestLoader loaderDefault = new TestLoader(configDefault);
        assertFalse("failOnMissingFile() should return false when the property is absent",
                loaderDefault.failOnMissingFile());
    }

    /**
     * Minimal concrete implementation of {@link AbstractLocationConfigSourceLoader}
     * required for testing the protected {@code failOnMissingFile()} method.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        TestLoader(Config config) {
            super(config);
        }

        @Override
        public Iterable<ConfigSource> loadConfigSources(ConfigSourceContext context) {
            // No actual config sources are needed for this test.
            return Collections.emptyList();
        }
    }
}
