package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDefaultInterceptors_66_STest {

    @Test
    public void testSetAddDefaultInterceptors() throws Exception {
        // ---------- case 1: default interceptors disabled ----------
        SmallRyeConfigBuilder builderNoDefaults = new SmallRyeConfigBuilder()
                .setAddDefaultInterceptors(false);
        SmallRyeConfig configNoDefaults = builderNoDefaults.build();

        // Access the private list of interceptor factories inside SmallRyeConfig
        Field factoriesField = SmallRyeConfig.class.getDeclaredField("configSourceInterceptorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigSourceInterceptorFactory> factoriesNoDefaults =
                (List<ConfigSourceInterceptorFactory>) factoriesField.get(configNoDefaults);

        // Verify that the ProfileConfigSourceInterceptor (a default interceptor) is NOT present
        boolean hasProfileInterceptorNoDefaults = factoriesNoDefaults.stream()
                .anyMatch(f -> f instanceof ProfileConfigSourceInterceptor);
        assertFalse("ProfileConfigSourceInterceptor should NOT be present when default interceptors are disabled",
                hasProfileInterceptorNoDefaults);

        // ---------- case 2: default interceptors enabled (explicitly) ----------
        SmallRyeConfigBuilder builderWithDefaults = new SmallRyeConfigBuilder()
                .setAddDefaultInterceptors(true);
        SmallRyeConfig configWithDefaults = builderWithDefaults.build();

        @SuppressWarnings("unchecked")
        List<ConfigSourceInterceptorFactory> factoriesWithDefaults =
                (List<ConfigSourceInterceptorFactory>) factoriesField.get(configWithDefaults);

        // Verify that the ProfileConfigSourceInterceptor (a default interceptor) IS present
        boolean hasProfileInterceptorWithDefaults = factoriesWithDefaults.stream()
                .anyMatch(f -> f instanceof ProfileConfigSourceInterceptor);
        assertTrue("ProfileConfigSourceInterceptor should be present when default interceptors are enabled",
                hasProfileInterceptorWithDefaults);
    }
}
