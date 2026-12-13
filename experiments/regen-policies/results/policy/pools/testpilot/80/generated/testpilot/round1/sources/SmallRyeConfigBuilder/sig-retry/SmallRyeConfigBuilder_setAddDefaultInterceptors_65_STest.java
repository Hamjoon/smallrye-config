package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDefaultInterceptors_65_STest {

    @Test
    public void testSetAddDefaultInterceptors() {
        // ---------- with default interceptors (addDefaultInterceptors = true) ----------
        SmallRyeConfigBuilder builderWith = new SmallRyeConfigBuilder();
        builderWith.setAddDefaultInterceptors(true);
        SmallRyeConfig configWith = builderWith.build();

        // Use the public API to obtain the interceptor factories
        List<?> factoriesWith = configWith.getConfigSourceInterceptorFactories();
        boolean hasProfileInterceptorWith = factoriesWith.stream()
                .anyMatch(f -> f.getClass().getSimpleName().contains("ProfileConfigSourceInterceptor"));
        assertTrue("ProfileConfigSourceInterceptor should be present when addDefaultInterceptors is true",
                hasProfileInterceptorWith);

        // ---------- without default interceptors (addDefaultInterceptors = false) ----------
        SmallRyeConfigBuilder builderWithout = new SmallRyeConfigBuilder();
        builderWithout.setAddDefaultInterceptors(false);
        SmallRyeConfig configWithout = builderWithout.build();

        List<?> factoriesWithout = configWithout.getConfigSourceInterceptorFactories();
        boolean hasProfileInterceptorWithout = factoriesWithout.stream()
                .anyMatch(f -> f.getClass().getSimpleName().contains("ProfileConfigSourceInterceptor"));
        assertFalse("ProfileConfigSourceInterceptor should NOT be present when addDefaultInterceptors is false",
                hasProfileInterceptorWithout);
    }
}
