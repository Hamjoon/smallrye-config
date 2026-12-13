package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;               // <-- fixed import
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertiesLocationConfigSourceFactory#getConfigSources(ConfigSourceContext)}.
 * The test verifies that the method returns a non‑null {@link Iterable} and that it
 * interacts with the supplied {@link ConfigSourceContext} (e.g. obtains the class loader).
 */
public class PropertiesLocationConfigSourcesFactory_getConfigSources_2_SBTest {

    @Test
    public void testGetConfigSources() {
        // Arrange: create the factory and a mock ConfigSourceContext
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        ConfigSourceContext mockContext = Mockito.mock(ConfigSourceContext.class);
        // The factory typically asks the context for a ClassLoader; return the current one.
        Mockito.when(mockContext.getClassLoader()).thenReturn(Thread.currentThread().getContextClassLoader());

        // Act: invoke the method under test
        Iterable<ConfigSource> result = factory.getConfigSources(mockContext);

        // Assert: the result must be non‑null and iterable
        assertNotNull("The returned Iterable must not be null", result);
        // It should be possible to iterate over it without throwing
        assertThat("Result should be an Iterable", result, instanceOf(Iterable.class));

        // Verify that the factory consulted the context for a ClassLoader (a typical interaction)
        Mockito.verify(mockContext, Mockito.atLeastOnce()).getClassLoader();

        // Additional sanity check: the iterable may be empty (no locations defined) but must not contain null elements
        for (ConfigSource cs : result) {
            assertNotNull("ConfigSource elements must not be null", cs);
        }
    }
}
