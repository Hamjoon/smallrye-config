package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withInterceptorFactories_23_SBTest {

    @Test
    public void testWithInterceptorFactories() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Mock two interceptor factories
        ConfigSourceInterceptorFactory factory1 = Mockito.mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory factory2 = Mockito.mock(ConfigSourceInterceptorFactory.class);

        // Add the factories via the method under test
        builder.withInterceptorFactories(factory1, factory2);

        // --------------------------------------------------------------------
        // Use reflection to inspect the private 'interceptors' list that the
        // builder maintains.  The list holds instances of the private inner class
        // SmallRyeConfigBuilder.InterceptorWithPriority which wraps each factory.
        // --------------------------------------------------------------------
        Field interceptorsField = SmallRyeConfigBuilder.class.getDeclaredField("interceptors");
        interceptorsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> interceptors = (List<Object>) interceptorsField.get(builder);
        assertNotNull("Interceptors list should not be null", interceptors);
        assertTrue("Interceptors list should contain at least the two added factories",
                interceptors.size() >= 2);

        // Find the private inner class InterceptorWithPriority
        Class<?> interceptorWithPriorityClass = null;
        for (Class<?> inner : SmallRyeConfigBuilder.class.getDeclaredClasses()) {
            if ("InterceptorWithPriority".equals(inner.getSimpleName())) {
                interceptorWithPriorityClass = inner;
                break;
            }
        }
        assertNotNull("InterceptorWithPriority inner class should exist", interceptorWithPriorityClass);

        // Verify that each added factory is wrapped inside an InterceptorWithPriority
        boolean foundFactory1 = false;
        boolean foundFactory2 = false;

        Field factoryField = interceptorWithPriorityClass.getDeclaredField("factory");
        factoryField.setAccessible(true);

        for (Object wrapper : interceptors) {
            if (interceptorWithPriorityClass.isInstance(wrapper)) {
                Object wrappedFactory = factoryField.get(wrapper);
                if (wrappedFactory == factory1) {
                    foundFactory1 = true;
                } else if (wrappedFactory == factory2) {
                    foundFactory2 = true;
                }
            }
        }

        assertTrue("Factory1 should be present in the interceptor list", foundFactory1);
        assertTrue("Factory2 should be present in the interceptor list", foundFactory2);
    }
}
