package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.spi.ConfigSourceInterceptorFactory;
import io.smallrye.config.spi.ConfigSourceInterceptor;
import io.smallrye.config.spi.ConfigSourceInterceptorContext;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SmallRyeConfigBuilder_withInterceptorFactories_23_STest {

    @Test
    public void testWithInterceptorFactories() {
        // Create a mock interceptor and its factory
        ConfigSourceInterceptor mockInterceptor = mock(ConfigSourceInterceptor.class);
        ConfigSourceInterceptorFactory mockFactory = mock(ConfigSourceInterceptorFactory.class);
        when(mockFactory.getConfigSourceInterceptor(any(ConfigSourceInterceptorContext.class)))
                .thenReturn(mockInterceptor);

        // Build a config using the builder and register the mock factory
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withInterceptorFactories(mockFactory);

        // Build the configuration – this should trigger the factory to create the interceptor
        SmallRyeConfig config = builder.build();

        // Verify that the factory was asked to create an interceptor during the build process
        verify(mockFactory, atLeastOnce()).getConfigSourceInterceptor(any(ConfigSourceInterceptorContext.class));

        // The built config should not be null and should contain the interceptor in its internal chain.
        // Since the interceptor list is private, we verify its effect indirectly:
        // calling getValue on a non‑existent property should go through the interceptor chain without error.
        // (The mock interceptor does nothing, so we just ensure the call completes.)
        assertNotNull("Config should be built", config);
        assertNull("Non‑existent property should return null",
                config.getOptionalValue("non.existent.property", String.class).orElse(null));
    }
}
