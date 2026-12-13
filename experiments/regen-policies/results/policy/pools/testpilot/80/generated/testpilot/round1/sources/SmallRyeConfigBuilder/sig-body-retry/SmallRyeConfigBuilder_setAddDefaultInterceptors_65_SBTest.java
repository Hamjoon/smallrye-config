package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDefaultInterceptors_65_SBTest {

    @Test
    public void testSetAddDefaultInterceptors() {
        // 1. When the flag is left at its default (true) the builder should add the default
        //    ProfileConfigSourceInterceptor factory.
        SmallRyeConfigBuilder builderWithDefaults = new SmallRyeConfigBuilder();
        boolean hasProfileFactoryByDefault = builderWithDefaults.getConfigSourceInterceptorFactories()
                .stream()
                .anyMatch(f -> f.getClass().getName()
                        .equals("io.smallrye.config.ProfileConfigSourceInterceptor$Factory"));
        // Build the config just to ensure the builder works, the factories are already inspected above.
        SmallRyeConfig configWithDefaults = builderWithDefaults.build();

        assertTrue("With default settings the ProfileConfigSourceInterceptor factory must be present",
                hasProfileFactoryByDefault);

        // 2. When the flag is explicitly set to false the builder must NOT add the default interceptors.
        SmallRyeConfigBuilder builderWithoutDefaults = new SmallRyeConfigBuilder()
                .setAddDefaultInterceptors(false);
        boolean hasProfileFactoryWhenDisabled = builderWithoutDefaults.getConfigSourceInterceptorFactories()
                .stream()
                .anyMatch(f -> f.getClass().getName()
                        .equals("io.smallrye.config.ProfileConfigSourceInterceptor$Factory"));
        // Build the config to complete the builder lifecycle.
        SmallRyeConfig configWithoutDefaults = builderWithoutDefaults.build();

        assertFalse("When addDefaultInterceptors(false) is used the ProfileConfigSourceInterceptor factory must NOT be present",
                hasProfileFactoryWhenDisabled);
    }
}
