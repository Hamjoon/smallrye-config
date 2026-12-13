package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.SmallRyeConfig;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_setAddDiscoveredInterceptors_63_SBTest {

    @Test
    public void testSetAddDiscoveredInterceptors() {
        // Build a config with discovered interceptors disabled
        SmallRyeConfig configWithoutDiscovered = new SmallRyeConfigBuilder()
                .setAddDiscoveredInterceptors(false)
                .addDefaultSources()          // ensure normal sources are present
                .build();

        List<ConfigSourceInterceptorFactory> factoriesWithout = configWithoutDiscovered.getConfigSourceInterceptorFactories();

        // The ProfileConfigSourceInterceptor (a discovered interceptor) must NOT be present
        assertThat("Discovered interceptors should be omitted when disabled",
                factoriesWithout,
                not(hasItem(instanceOf(ProfileConfigSourceInterceptor.class))));

        // Build a config with discovered interceptors enabled (the default)
        SmallRyeConfig configWithDiscovered = new SmallRyeConfigBuilder()
                .setAddDiscoveredInterceptors(true)
                .addDefaultSources()
                .build();

        List<ConfigSourceInterceptorFactory> factoriesWith = configWithDiscovered.getConfigSourceInterceptorFactories();

        // The ProfileConfigSourceInterceptor must be present when discovery is enabled
        assertThat("Discovered interceptors should be present when enabled",
                factoriesWith,
                hasItem(instanceOf(ProfileConfigSourceInterceptor.class)));
    }
}
