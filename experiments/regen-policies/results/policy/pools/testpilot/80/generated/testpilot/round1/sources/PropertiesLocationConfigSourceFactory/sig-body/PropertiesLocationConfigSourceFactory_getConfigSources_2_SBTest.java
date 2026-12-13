package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertiesLocationConfigSourceFactory#getConfigSources(ConfigSourceContext)}.
 * The factory should return an empty {@link Iterable} when the
 * {@code smallrye.config.locations} property is not defined in the supplied
 * {@link ConfigSourceContext}.
 */
public class PropertiesLocationConfigSourceFactory_getConfigSources_2_SBTest {

    @Test
    public void testGetConfigSources() {
        // Arrange: mock a ConfigSourceContext that does NOT provide a locations property
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(context.getValue("smallrye.config.locations")).thenReturn(null);

        // Act: invoke the factory
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        Iterable<ConfigSource> result = factory.getConfigSources(context);

        // Assert: the result must be non‑null and contain no ConfigSource instances
        assertNotNull("The returned Iterable must not be null", result);
        assertFalse("The Iterable should be empty when no locations are configured",
                result.iterator().hasNext());
    }
}
