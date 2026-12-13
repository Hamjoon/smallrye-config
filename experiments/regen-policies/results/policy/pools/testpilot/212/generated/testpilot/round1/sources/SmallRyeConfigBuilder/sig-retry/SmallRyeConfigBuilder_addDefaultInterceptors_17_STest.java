package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultInterceptors_17_STest {

    @Test
    public void testAddDefaultInterceptors() throws Exception {
        // Create a fresh builder and invoke the method under test
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.addDefaultInterceptors();

        // The builder keeps its interceptor factories in a private List field.
        // The exact field name may vary between versions, so we locate it
        // dynamically by looking for a List‑typed field.
        Field factoriesField = null;
        for (Field field : SmallRyeConfigBuilder.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(field.getType())) {
                factoriesField = field;
                break;
            }
        }
        assertNotNull("Could not locate the List field that holds interceptor factories", factoriesField);
        factoriesField.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<ConfigSourceInterceptorFactory> factories =
                (List<ConfigSourceInterceptorFactory>) factoriesField.get(builder);

        // The list must not be empty – the default interceptors should have been added.
        assertNotNull("Interceptor factories list should not be null", factories);
        assertFalse("Interceptor factories list should contain at least one element", factories.isEmpty());

        // Verify that the ProfileConfigSourceInterceptor factory is present.
        boolean profileFactoryFound = factories.stream()
                .anyMatch(factory -> {
                    Class<?> clazz = factory.getClass();
                    // Most implementations are inner classes of ProfileConfigSourceInterceptor
                    Class<?> enclosing = clazz.getEnclosingClass();
                    if (enclosing != null && enclosing.equals(ProfileConfigSourceInterceptor.class)) {
                        return true;
                    }
                    // Some versions may use a lambda or a generated class – fall back to name check
                    return clazz.getSimpleName().contains("ProfileConfigSourceInterceptor");
                });

        assertTrue("Default interceptors should contain the ProfileConfigSourceInterceptor factory", profileFactoryFound);
    }
}
