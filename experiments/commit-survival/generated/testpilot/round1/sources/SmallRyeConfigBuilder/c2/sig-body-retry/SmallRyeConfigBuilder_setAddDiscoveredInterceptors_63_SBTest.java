package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_setAddDiscoveredInterceptors_63_SBTest {

    @Test
    public void testSetAddDiscoveredInterceptors() {
        // Build a config with discovered interceptors disabled
        SmallRyeConfigBuilder builderWithout = new SmallRyeConfigBuilder()
                .setAddDiscoveredInterceptors(false)
                .addDefaultSources();          // ensure normal sources are present

        List<ConfigSourceInterceptorFactory> factoriesWithout = builderWithout.getConfigSourceInterceptorFactories();

        // The ProfileConfigSourceInterceptor (a discovered interceptor) must NOT be present
        assertThat("Discovered interceptors should be omitted when disabled",
                factoriesWithout,
                not(hasItem(instanceOf(ProfileConfigSourceInterceptor.class))));

        // Build the actual config (the config itself is not needed for the assertions)
        builderWithout.build();

        // Build a config with discovered interceptors enabled (the default)
        SmallRyeConfigBuilder builderWith = new SmallRyeConfigBuilder()
                .setAddDiscoveredInterceptors(true)
                .addDefaultSources();

        List<ConfigSourceInterceptorFactory> factoriesWith = builderWith.getConfigSourceInterceptorFactories();

        // The ProfileConfigSourceInterceptor must be present when discovery is enabled
        assertThat("Discovered interceptors should be present when enabled",
                factoriesWith,
                hasItem(instanceOf(ProfileConfigSourceInterceptor.class)));

        // Build the actual config (again, not needed for the assertions)
        builderWith.build();
    }
}
