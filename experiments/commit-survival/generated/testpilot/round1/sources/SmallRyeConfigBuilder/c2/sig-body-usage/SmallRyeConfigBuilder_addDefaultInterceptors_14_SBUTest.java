package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfigBuilder#addDefaultInterceptors()}.
 */
public class SmallRyeConfigBuilder_addDefaultInterceptors_14_SBUTest {

    @Test
    public void testAddDefaultInterceptors() {
        // Build a config with the default interceptors enabled
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultInterceptors()
                .build();

        // Retrieve the interceptor factories that the config was built with
        List<ConfigSourceInterceptorFactory> factories = config.getConfigSourceInterceptorFactories();

        // The default set must contain the ProfileConfigSourceInterceptor factory
        assertThat("ProfileConfigSourceInterceptor factory should be present",
                factories, hasItem(ProfileConfigSourceInterceptor.FACTORY));
    }
}
