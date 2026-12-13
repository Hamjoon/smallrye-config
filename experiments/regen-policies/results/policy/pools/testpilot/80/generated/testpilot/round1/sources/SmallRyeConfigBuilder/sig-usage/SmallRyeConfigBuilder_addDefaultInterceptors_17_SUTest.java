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
        // Build a config with only the default interceptors added
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultInterceptors()
                .build();

        // Retrieve the interceptor factories that the builder registered
        List<ConfigSourceInterceptorFactory> factories = config.getConfigSourceInterceptorFactories();

        // There should be at least one interceptor (the profile interceptor)
        assertNotNull("Interceptor factories list must not be null", factories);
        assertFalse("Interceptor factories list must contain at least one element", factories.isEmpty());

        // Verify that the profile interceptor is present
        assertThat("ProfileConfigSourceInterceptor should be registered by default",
                factories,
                Matchers.hasItem(Matchers.instanceOf(ProfileConfigSourceInterceptor.class)));
    }
}
