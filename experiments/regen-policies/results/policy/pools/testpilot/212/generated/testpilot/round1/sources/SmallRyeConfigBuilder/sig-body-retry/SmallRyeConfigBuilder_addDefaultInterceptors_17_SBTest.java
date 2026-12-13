package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_addDefaultInterceptors_17_SBTest {

    @Test
    public void testAddDefaultInterceptors() {
        // Builder with default interceptors enabled
        SmallRyeConfigBuilder builderWith = new SmallRyeConfigBuilder();
        builderWith.addDefaultInterceptors();
        SmallRyeConfig configWith = builderWith.build();

        // The builder (not the config) holds the interceptor factories that will be used
        List<ConfigSourceInterceptorFactory> factoriesWith = builderWith.getConfigSourceInterceptorFactories();
        assertThat(
                "When addDefaultInterceptors() is called, the ProfileConfigSourceInterceptor must be present",
                factoriesWith,
                hasItem(instanceOf(ProfileConfigSourceInterceptor.class)));

        // Builder without default interceptors
        SmallRyeConfigBuilder builderWithout = new SmallRyeConfigBuilder();
        SmallRyeConfig configWithout = builderWithout.build();

        List<ConfigSourceInterceptorFactory> factoriesWithout = builderWithout.getConfigSourceInterceptorFactories();
        assertThat(
                "When addDefaultInterceptors() is NOT called, the ProfileConfigSourceInterceptor must NOT be present",
                factoriesWithout,
                not(hasItem(instanceOf(ProfileConfigSourceInterceptor.class))));
    }
}
