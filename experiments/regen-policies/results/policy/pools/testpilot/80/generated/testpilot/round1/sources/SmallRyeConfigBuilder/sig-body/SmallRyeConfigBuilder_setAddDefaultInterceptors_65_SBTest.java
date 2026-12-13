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
        SmallRyeConfig configWithDefaults = new SmallRyeConfigBuilder()
                .build();

        boolean hasProfileFactoryByDefault = configWithDefaults.getConfigSourceInterceptorFactories()
                .stream()
                .anyMatch(f -> f.getClass().getName()
                        .equals("io.smallrye.config.ProfileConfigSourceInterceptor$Factory"));

        assertTrue("With default settings the ProfileConfigSourceInterceptor factory must be present",
                hasProfileFactoryByDefault);

        // 2. When the flag is explicitly set to false the builder must NOT add the default interceptors.
        SmallRyeConfig configWithoutDefaults = new SmallRyeConfigBuilder()
                .setAddDefaultInterceptors(false)
                .build();

        boolean hasProfileFactoryWhenDisabled = configWithoutDefaults.getConfigSourceInterceptorFactories()
                .stream()
                .anyMatch(f -> f.getClass().getName()
                        .equals("io.smallrye.config.ProfileConfigSourceInterceptor$Factory"));

        assertFalse("When addDefaultInterceptors(false) is used the ProfileConfigSourceInterceptor factory must NOT be present",
                hasProfileFactoryWhenDisabled);
    }
}
