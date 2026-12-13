package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;               // <-- fixed import
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertiesLocationConfigSourceFactory#getConfigSources(ConfigSourceContext)}.
 * The factory delegates to its superclass; when no location property is defined it should
 * return an empty {@link Iterable}.
 */
public class PropertiesLocationConfigSourceFactory_getConfigSources_2_SBTest {

    @Test
    public void testGetConfigSources() {
        // Preserve any existing property and clean up afterwards
        final String propName = "smallrye.config.locations";
        final String original = System.getProperty(propName);
        try {
            // Ensure the property is not set so the factory has nothing to load
            System.clearProperty(propName);

            // Mock the ConfigSourceContext – the factory only uses the class loader
            ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
            Mockito.when(context.getClassLoader())
                   .thenReturn(Thread.currentThread().getContextClassLoader());

            // Create the factory and invoke the method under test
            PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
            Iterable<ConfigSource> sources = factory.getConfigSources(context);

            // Verify the result is a non‑null, empty iterable
            assertNotNull("The returned Iterable must not be null", sources);
            assertFalse("The Iterable should be empty when no locations are configured",
                        sources.iterator().hasNext());

            // Verify that the factory consulted the context for the class loader
            Mockito.verify(context).getClassLoader();
        } finally {
            // Restore the original system property value, if any
            if (original != null) {
                System.setProperty(propName, original);
            } else {
                System.clearProperty(propName);
            }
        }
    }
}
