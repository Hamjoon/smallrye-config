package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ServiceLoader;
import java.util.function.Function;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverInterceptors_9_SBTest {

    // Dummy interceptor implementation
    static class DummyInterceptor implements ConfigSourceInterceptor {
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // No‑op implementation for the test – we just return null.
            return null;
        }
    }

    // Dummy factory implementation
    static class DummyFactory implements ConfigSourceInterceptorFactory {
        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new DummyInterceptor();
        }
    }

    @Test
    public void testDiscoverInterceptors() {
        // Prepare dummy instances
        DummyInterceptor dummyInterceptor = new DummyInterceptor();
        DummyFactory dummyFactory = new DummyFactory();

        // Mock ServiceLoader.load(...) for both interceptor and factory types
        try (MockedStatic<ServiceLoader> mocked = Mockito.mockStatic(ServiceLoader.class)) {

            // Mock ServiceLoader for ConfigSourceInterceptor
            ServiceLoader<ConfigSourceInterceptor> interceptorLoader = Mockito.mock(ServiceLoader.class);
            Iterator<ConfigSourceInterceptor> interceptorIter = Collections.singletonList(dummyInterceptor).iterator();
            Mockito.when(interceptorLoader.iterator()).thenReturn(interceptorIter);
            mocked.when(() -> ServiceLoader.load(ConfigSourceInterceptor.class, Mockito.any()))
                  .thenReturn(interceptorLoader);

            // Mock ServiceLoader for ConfigSourceInterceptorFactory
            ServiceLoader<ConfigSourceInterceptorFactory> factoryLoader = Mockito.mock(ServiceLoader.class);
            Iterator<ConfigSourceInterceptorFactory> factoryIter = Collections.singletonList(dummyFactory).iterator();
            Mockito.when(factoryLoader.iterator()).thenReturn(factoryIter);
            mocked.when(() -> ServiceLoader.load(ConfigSourceInterceptorFactory.class, Mockito.any()))
                  .thenReturn(factoryLoader);

            // Build the config builder and invoke the package‑private method
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            List<?> result = builder.discoverInterceptors();

            // Verify we got exactly two entries (one interceptor, one factory)
            assertEquals("Expected two discovered interceptors (one interceptor, one factory)",
                         2, result.size());

            // The returned objects are instances of the private inner class InterceptorWithPriority.
            // We inspect the private fields to retrieve the wrapped objects.
            Object first = result.get(0);
            Object second = result.get(1);

            // Helper to extract the wrapped object (either field "interceptor" or "factory")
            Function<Object, Object> unwrap = wrapper -> {
                try {
                    java.lang.reflect.Field f = wrapper.getClass().getDeclaredField("interceptor");
                    f.setAccessible(true);
                    return f.get(wrapper);
                } catch (NoSuchFieldException e) {
                    try {
                        java.lang.reflect.Field f = wrapper.getClass().getDeclaredField("factory");
                        f.setAccessible(true);
                        return f.get(wrapper);
                    } catch (Exception ex) {
                        throw new RuntimeException("Unable to unwrap InterceptorWithPriority", ex);
                    }
                } catch (Exception e) {
                    throw new RuntimeException("Unable to unwrap InterceptorWithPriority", e);
                }
            };

            Object unwrappedFirst = unwrap.apply(first);
            Object unwrappedSecond = unwrap.apply(second);

            List<Object> unwrapped = Arrays.asList(unwrappedFirst, unwrappedSecond);
            assertTrue("DummyInterceptor should be discovered", unwrapped.contains(dummyInterceptor));
            assertTrue("DummyFactory should be discovered", unwrapped.contains(dummyFactory));
        }
    }
}
