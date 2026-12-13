package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests for {@link SmallRyeConfigBuilder#addDefaultInterceptors()}.
 */
public class SmallRyeConfigBuilder_addDefaultInterceptors_14_SBUTest {

    @Test
    public void testAddDefaultInterceptors() {
        // Create a builder with the default interceptors enabled
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .addDefaultInterceptors();

        // Retrieve the interceptor factories that the builder was configured with
        List<ConfigSourceInterceptorFactory> factories = builder.getConfigSourceInterceptorFactories();

        // Build the configuration (the actual config instance is not needed for this assertion)
        SmallRyeConfig config = builder.build();

        // The default set must contain the ProfileConfigSourceInterceptor factory
        assertThat("ProfileConfigSourceInterceptor factory should be present",
                factories, hasItem(instanceOf(ProfileConfigSourceInterceptor.Factory.class)));
    }
}
