package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#getClassLoader()}.
 */
public class SmallRyeConfigBuilder_getClassLoader_51_STest {

    @Test
    public void testGetClassLoader() {
        // Create a builder with the default configuration
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The default class loader should never be null (it falls back to the
        // thread context class loader or the builder's own class loader)
        ClassLoader defaultLoader = builder.getClassLoader();
        assertNotNull("Default class loader must not be null", defaultLoader);

        // Create a mock ClassLoader to inject
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);

        // Set the custom class loader on the builder using the fluent API
        builder.withClassLoader(mockLoader);

        // Verify that getClassLoader now returns the injected mock
        ClassLoader returnedLoader = builder.getClassLoader();
        assertSame(
                "The class loader returned by getClassLoader() should be the one set via withClassLoader()",
                mockLoader,
                returnedLoader);
    }
}
