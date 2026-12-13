package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link SmallRyeConfigBuilder#discoverValidator()}.
 *
 * The {@code discoverValidator()} method never returns {@code null}. When no
 * {@link ConfigValidator} implementation is found via the service loader it
 * falls back to the built‑in no‑op validator {@link ConfigValidator#NOOP}.
 * This test therefore verifies that the fallback is used when the context
 * class loader cannot locate any service definitions.
 */
public class SmallRyeConfigBuilder_discoverValidator_10_STest {

    @Test
    public void testDiscoverValidator() {
        // Preserve the original context class loader
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            // Use an isolated class loader that has no META‑INF/services entries
            ClassLoader empty = new URLClassLoader(new URL[0], null);
            Thread.currentThread().setContextClassLoader(empty);

            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            ConfigValidator validator = builder.discoverValidator();

            // When no ConfigValidator implementation is discoverable the method
            // should return the built‑in no‑op validator, never null.
            assertNotNull("Expected a validator (the built‑in NOOP) to be returned", validator);
            assertSame("Expected the built‑in NOOP validator to be returned",
                       ConfigValidator.NOOP, validator);
        } finally {
            // Restore the original class loader to avoid side‑effects for other tests
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
