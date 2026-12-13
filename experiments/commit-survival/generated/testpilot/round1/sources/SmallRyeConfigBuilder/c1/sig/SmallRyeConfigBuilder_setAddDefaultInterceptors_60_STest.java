package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.SmallRyeConfig;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDefaultInterceptors(boolean)}.
 */
public class SmallRyeConfigBuilder_setAddDefaultInterceptors_60_STest {

    @Test
    public void testSetAddDefaultInterceptors() {
        // When default interceptors are added, the Profile interceptor must be present
        SmallRyeConfigBuilder builderWithDefaults = new SmallRyeConfigBuilder()
                .setAddDefaultInterceptors(true);
        SmallRyeConfig configWithDefaults = builderWithDefaults.build();
        List<ConfigSourceInterceptorFactory> factoriesWithDefaults =
                configWithDefaults.getConfigSourceInterceptorFactories();

        assertThat("Profile interceptor should be present when defaults are added",
                factoriesWithDefaults,
                Matchers.hasItem(Matchers.instanceOf(ProfileConfigSourceInterceptor.Factory.class)));

        // When default interceptors are disabled, the Profile interceptor must NOT be present
        SmallRyeConfigBuilder builderWithoutDefaults = new SmallRyeConfigBuilder()
                .setAddDefaultInterceptors(false);
        SmallRyeConfig configWithoutDefaults = builderWithoutDefaults.build();
        List<ConfigSourceInterceptorFactory> factoriesWithoutDefaults =
                configWithoutDefaults.getConfigSourceInterceptorFactories();

        assertThat("Profile interceptor should NOT be present when defaults are disabled",
                factoriesWithoutDefaults,
                Matchers.not(Matchers.hasItem(Matchers.instanceOf(ProfileConfigSourceInterceptor.Factory.class))));
    }
}
