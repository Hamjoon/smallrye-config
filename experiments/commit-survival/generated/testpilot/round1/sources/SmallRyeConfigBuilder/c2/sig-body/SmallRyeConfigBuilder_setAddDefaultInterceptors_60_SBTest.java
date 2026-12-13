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
        SmallRyeConfig configNoDefaults = builderNoDefaults.build();

        // Use reflection to obtain the internal list of interceptor factories
        Field factoriesField = SmallRyeConfig.class.getDeclaredField("configSourceInterceptorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> factoriesNoDefaults = (List<Object>) factoriesField.get(configNoDefaults);

        // When default interceptors are disabled the list must be empty
        assertTrue("Interceptor factories list should be empty when defaults are disabled",
                factoriesNoDefaults.isEmpty());

        // ---------- case 2: default interceptors enabled (default behaviour) ----------
        SmallRyeConfigBuilder builderWithDefaults = new SmallRyeConfigBuilder(); // defaults to true
        SmallRyeConfig configWithDefaults = builderWithDefaults.build();

        @SuppressWarnings("unchecked")
        List<Object> factoriesWithDefaults = (List<Object>) factoriesField.get(configWithDefaults);

        // When defaults are enabled the list must contain at least one factory (e.g., profile interceptor)
        assertFalse("Interceptor factories list should contain default factories when enabled",
                factoriesWithDefaults.isEmpty());
    }
}
