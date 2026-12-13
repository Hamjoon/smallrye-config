package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDefaultInterceptors_60_SBTest {

    @Test
    public void testSetAddDefaultInterceptors() throws Exception {
        // ---------- case 1: default interceptors disabled ----------
        SmallRyeConfigBuilder builderNoDefaults = new SmallRyeConfigBuilder()
                .setAddDefaultInterceptors(false);
        // The builder holds the interceptor factories before the Config instance is created.
        Field factoriesField = SmallRyeConfigBuilder.class.getDeclaredField("configSourceInterceptorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> factoriesNoDefaults = (List<Object>) factoriesField.get(builderNoDefaults);

        // When default interceptors are disabled the list must be empty
        assertTrue("Interceptor factories list should be empty when defaults are disabled",
                factoriesNoDefaults.isEmpty());

        // Build the config just to ensure the builder can still create a config instance
        SmallRyeConfig configNoDefaults = builderNoDefaults.build();
        assertNotNull("Config should be built even when default interceptors are disabled", configNoDefaults);

        // ---------- case 2: default interceptors enabled (default behaviour) ----------
        SmallRyeConfigBuilder builderWithDefaults = new SmallRyeConfigBuilder(); // defaults to true
        @SuppressWarnings("unchecked")
        List<Object> factoriesWithDefaults = (List<Object>) factoriesField.get(builderWithDefaults);

        // When defaults are enabled the list must contain at least one factory (e.g., profile interceptor)
        assertFalse("Interceptor factories list should contain default factories when enabled",
                factoriesWithDefaults.isEmpty());

        // Also verify that a config can be built successfully
        SmallRyeConfig configWithDefaults = builderWithDefaults.build();
        assertNotNull("Config should be built when default interceptors are enabled", configWithDefaults);
    }
}
