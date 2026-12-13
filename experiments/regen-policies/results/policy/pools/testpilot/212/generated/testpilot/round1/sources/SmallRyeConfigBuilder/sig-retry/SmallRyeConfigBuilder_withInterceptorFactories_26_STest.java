package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#withInterceptorFactories(ConfigSourceInterceptorFactory...)}.
 */
public class SmallRyeConfigBuilder_withInterceptorFactories_26_STest {

    @Test
    public void testWithInterceptorFactories() {
        // Arrange: create a mock interceptor factory
        ConfigSourceInterceptorFactory mockFactory = Mockito.mock(ConfigSourceInterceptorFactory.class);
        // The factory must return a non‑null interceptor when invoked; we can return a simple mock.
        ConfigSourceInterceptor mockInterceptor = Mockito.mock(ConfigSourceInterceptor.class);
        Mockito.when(mockFactory.getConfigSourceInterceptor(Mockito.any(ConfigSourceInterceptorContext.class)))
               .thenReturn(mockInterceptor);

        // Act: configure the builder with the mock factory and build the config
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withInterceptorFactories(mockFactory);
        SmallRyeConfig config = builder.build();

        // Assert: the builder produced a config instance
        assertNotNull("Config should not be null after building", config);

        // Verify that the factory's getConfigSourceInterceptor method was called during the build process
        Mockito.verify(mockFactory, Mockito.atLeastOnce())
               .getConfigSourceInterceptor(Mockito.any(ConfigSourceInterceptorContext.class));

        // Additionally, ensure that the config contains at least one config source (the default one)
        assertTrue("Config should contain at least one config source",
                config.getConfigSources().iterator().hasNext());
    }
}
