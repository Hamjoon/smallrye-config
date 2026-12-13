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

        // The builder keeps its interceptor factories in a private field called
        // "interceptorFactories".  Use reflection to obtain it.
        Field f = SmallRyeConfigBuilder.class.getDeclaredField("interceptorFactories");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigSourceInterceptorFactory> factories = (List<ConfigSourceInterceptorFactory>) f.get(builder);

        // The list must not be empty – the default interceptors should have been added.
        assertNotNull("Interceptor factories list should not be null", factories);
        assertFalse("Interceptor factories list should contain at least one element", factories.isEmpty());

        // Verify that the ProfileConfigSourceInterceptor factory is present.
        boolean profileFactoryFound = factories.stream()
                .anyMatch(factory -> {
                    Class<?> enclosing = factory.getClass().getEnclosingClass();
                    return enclosing != null && enclosing.equals(ProfileConfigSourceInterceptor.class);
                });

        assertTrue("Default interceptors should contain the ProfileConfigSourceInterceptor factory", profileFactoryFound);
    }
}
