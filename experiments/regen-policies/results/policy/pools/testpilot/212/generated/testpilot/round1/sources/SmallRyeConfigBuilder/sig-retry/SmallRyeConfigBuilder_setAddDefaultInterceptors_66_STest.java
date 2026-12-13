package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDefaultInterceptors_66_STest {

    /**
     * Retrieves the list of {@link ConfigSourceInterceptorFactory} (or {@link io.smallrye.config.ConfigSourceInterceptor})
     * from a {@link SmallRyeConfig} instance using reflection.
     *
     * <p>The internal representation of the interceptors changed between SmallRye Config versions:
     * older versions stored factories in a private field called {@code configSourceInterceptorFactories},
     * newer versions expose them via a public {@code getConfigSourceInterceptors()} method.
     * This helper abstracts over those differences so the test works with any supported version.</p>
     */
    @SuppressWarnings("unchecked")
    private List<Object> getInterceptorList(SmallRyeConfig config) throws Exception {
        // First try the public accessor (newer versions)
        try {
            Method getter = SmallRyeConfig.class.getMethod("getConfigSourceInterceptors");
            return (List<Object>) getter.invoke(config);
        } catch (NoSuchMethodException ignored) {
            // Fall back to the private field used in older versions
            try {
                java.lang.reflect.Field field = SmallRyeConfig.class.getDeclaredField("configSourceInterceptorFactories");
                field.setAccessible(true);
                return (List<Object>) field.get(config);
            } catch (NoSuchFieldException e) {
                // If the field name changed again, try the alternative name used in some releases
                java.lang.reflect.Field altField = SmallRyeConfig.class.getDeclaredField("configSourceInterceptors");
                altField.setAccessible(true);
                return (List<Object>) altField.get(config);
            }
        }
    }

    @Test
    public void testSetAddDefaultInterceptors() throws Exception {
        // ---------- case 1: default interceptors disabled ----------
        SmallRyeConfigBuilder builderNoDefaults = new SmallRyeConfigBuilder()
                .setAddDefaultInterceptors(false);
        SmallRyeConfig configNoDefaults = builderNoDefaults.build();

        List<Object> interceptorsNoDefaults = getInterceptorList(configNoDefaults);

        // Verify that the ProfileConfigSourceInterceptor (a default interceptor) is NOT present
        boolean hasProfileInterceptorNoDefaults = interceptorsNoDefaults.stream()
                .anyMatch(i -> i instanceof ProfileConfigSourceInterceptor);
        assertFalse("ProfileConfigSourceInterceptor should NOT be present when default interceptors are disabled",
                hasProfileInterceptorNoDefaults);

        // ---------- case 2: default interceptors enabled (explicitly) ----------
        SmallRyeConfigBuilder builderWithDefaults = new SmallRyeConfigBuilder()
                .setAddDefaultInterceptors(true);
        SmallRyeConfig configWithDefaults = builderWithDefaults.build();

        List<Object> interceptorsWithDefaults = getInterceptorList(configWithDefaults);

        // Verify that the ProfileConfigSourceInterceptor (a default interceptor) IS present
        boolean hasProfileInterceptorWithDefaults = interceptorsWithDefaults.stream()
                .anyMatch(i -> i instanceof ProfileConfigSourceInterceptor);
        assertTrue("ProfileConfigSourceInterceptor should be present when default interceptors are enabled",
                hasProfileInterceptorWithDefaults);
    }
}
