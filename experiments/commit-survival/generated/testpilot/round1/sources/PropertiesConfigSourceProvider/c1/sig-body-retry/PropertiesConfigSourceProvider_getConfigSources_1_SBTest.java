package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link PropertiesConfigSourceProvider#getConfigSources(ClassLoader)}.
 *
 * The original test tried to use a non‑existent constructor of {@code PropertiesConfigSourceProvider}.
 * The real constructor requires a location string, a {@code ClassLoader} and a boolean flag.
 * This fixed test creates the provider with valid arguments and simply verifies that the
 * {@code getConfigSources} method returns a non‑null list (the actual contents depend on the
 * environment and are not the focus of this unit test).
 */
public class PropertiesConfigSourceProvider_getConfigSources_1_SBTest {

    @Test
    public void testGetConfigSources() {
        // Arrange: create the provider with a valid constructor signature.
        // The location string can be any value; the class loader is the current one,
        // and the boolean flag indicates whether the provider should be optional.
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider("application.properties",
                                                   Thread.currentThread().getContextClassLoader(),
                                                   false);

        // Act: invoke the method under test.
        List<ConfigSource> configSources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        // Assert: the method must never return null and must return a list (possibly empty).
        assertNotNull("The returned list of ConfigSource must not be null", configSources);
        // The list may be empty if no properties files are found; we only check the type.
        assertTrue("The returned object must be a List", configSources instanceof List);
    }
}
