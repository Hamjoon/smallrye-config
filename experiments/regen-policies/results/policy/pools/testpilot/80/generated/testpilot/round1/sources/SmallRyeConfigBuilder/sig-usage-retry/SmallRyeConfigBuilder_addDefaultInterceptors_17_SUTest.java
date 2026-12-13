package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfigBuilder#addDefaultInterceptors()}.
 */
public class SmallRyeConfigBuilder_addDefaultInterceptors_17_SUTest {

    @Test
    public void testAddDefaultInterceptors() {
        // Create a builder and add the default interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .addDefaultInterceptors();

        // Retrieve the interceptor factories that the builder registered
        List<ConfigSourceInterceptorFactory> factories = builder.getConfigSourceInterceptorFactories();

        // There should be at least one interceptor (the profile interceptor)
        assertNotNull("Interceptor factories list must not be null", factories);
        assertFalse("Interceptor factories list must contain at least one element", factories.isEmpty());

        // Verify that the profile interceptor is present
        assertThat("ProfileConfigSourceInterceptor should be registered by default",
                factories,
                Matchers.hasItem(Matchers.instanceOf(ProfileConfigSourceInterceptor.class)));

        // Finally build the config to ensure the builder works end‑to‑end
        SmallRyeConfig config = builder.build();
        assertNotNull("Config must not be null after building", config);
    }
}
