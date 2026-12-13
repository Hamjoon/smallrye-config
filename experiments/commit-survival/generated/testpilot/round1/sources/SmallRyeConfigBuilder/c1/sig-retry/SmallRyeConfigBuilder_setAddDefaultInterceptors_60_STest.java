package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDefaultInterceptors(boolean)}.
 */
public class SmallRyeConfigBuilder_setAddDefaultInterceptors_60_STest {

    private static final String PROFILE_FACTORY_CLASS_NAME =
            "io.smallrye.config.ProfileConfigSourceInterceptor$Factory";

    @Test
    public void testSetAddDefaultInterceptors() {
        // When default interceptors are added, the Profile interceptor must be present
        SmallRyeConfigBuilder builderWithDefaults = new SmallRyeConfigBuilder()
                .setAddDefaultInterceptors(true);
        // The builder exposes the list of interceptor factories that will be used
        List<ConfigSourceInterceptorFactory> factoriesWithDefaults =
                builderWithDefaults.getConfigSourceInterceptorFactories();

        boolean hasProfileFactoryWithDefaults = factoriesWithDefaults.stream()
                .anyMatch(f -> f.getClass().getName().equals(PROFILE_FACTORY_CLASS_NAME));

        assertTrue("Profile interceptor should be present when defaults are added",
                hasProfileFactoryWithDefaults);

        // When default interceptors are disabled, the Profile interceptor must NOT be present
        SmallRyeConfigBuilder builderWithoutDefaults = new SmallRyeConfigBuilder()
                .setAddDefaultInterceptors(false);
        List<ConfigSourceInterceptorFactory> factoriesWithoutDefaults =
                builderWithoutDefaults.getConfigSourceInterceptorFactories();

        boolean hasProfileFactoryWithoutDefaults = factoriesWithoutDefaults.stream()
                .anyMatch(f -> f.getClass().getName().equals(PROFILE_FACTORY_CLASS_NAME));

        assertFalse("Profile interceptor should NOT be present when defaults are disabled",
                hasProfileFactoryWithoutDefaults);
    }
}
