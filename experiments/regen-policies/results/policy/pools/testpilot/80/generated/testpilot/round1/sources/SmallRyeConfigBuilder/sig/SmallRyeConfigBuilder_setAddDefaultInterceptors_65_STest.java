package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDefaultInterceptors_65_STest {

    @Test
    public void testSetAddDefaultInterceptors() throws Exception {
        // ---------- with default interceptors (addDefaultInterceptors = true) ----------
        SmallRyeConfigBuilder builderWith = new SmallRyeConfigBuilder();
        builderWith.setAddDefaultInterceptors(true);
        SmallRyeConfig configWith = builderWith.build();

        List<?> factoriesWith = (List<?>) getPrivateField(configWith, "interceptorFactories");
        boolean hasProfileInterceptorWith = factoriesWith.stream()
                .anyMatch(f -> f.getClass().getSimpleName().contains("ProfileConfigSourceInterceptor"));
        assertTrue("ProfileConfigSourceInterceptor should be present when addDefaultInterceptors is true",
                hasProfileInterceptorWith);

        // ---------- without default interceptors (addDefaultInterceptors = false) ----------
        SmallRyeConfigBuilder builderWithout = new SmallRyeConfigBuilder();
        builderWithout.setAddDefaultInterceptors(false);
        SmallRyeConfig configWithout = builderWithout.build();

        List<?> factoriesWithout = (List<?>) getPrivateField(configWithout, "interceptorFactories");
        boolean hasProfileInterceptorWithout = factoriesWithout.stream()
                .anyMatch(f -> f.getClass().getSimpleName().contains("ProfileConfigSourceInterceptor"));
        assertFalse("ProfileConfigSourceInterceptor should NOT be present when addDefaultInterceptors is false",
                hasProfileInterceptorWithout);
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target the object from which to read the field
     * @param name   the field name
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }
}
