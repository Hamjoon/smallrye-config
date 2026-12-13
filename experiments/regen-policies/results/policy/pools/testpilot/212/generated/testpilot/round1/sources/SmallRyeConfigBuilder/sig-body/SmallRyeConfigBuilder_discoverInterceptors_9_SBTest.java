package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;
import java.util.ServiceLoader;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverInterceptors_9_SBTest {

    // Dummy interceptor implementation
    static class DummyInterceptor implements ConfigSourceInterceptor {
        // all methods are no‑ops – the interface has default methods in recent versions,
        // otherwise we could leave them empty.
    }

    // Dummy factory implementation
    static class DummyFactory implements ConfigSourceInterceptorFactory {
        @Override
        public ConfigSourceInterceptor getConfigSourceInterceptor(ConfigSourceInterceptorContext context) {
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
            mocked.when(() -> ServiceLoader.load(ConfigSourceInterceptor.class, Mockito.any()))
                  .thenReturn(ServiceLoader.of(dummyInterceptor));

            mocked.when(() -> ServiceLoader.load(ConfigSourceInterceptorFactory.class, Mockito.any()))
                  .thenReturn(ServiceLoader.of(dummyFactory));

            // Build the config builder and invoke the package‑private method
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            List<?> result = builder.discoverInterceptors();

            // Verify we got exactly two entries
            assertEquals("Expected two discovered interceptors (one interceptor, one factory)",
                         2, result.size());

            // The returned objects are instances of the private inner class InterceptorWithPriority.
            // We inspect the private fields to retrieve the wrapped objects.
            Object first = result.get(0);
            Object second = result.get(1);

            // Helper to extract the wrapped object (either field "interceptor" or "factory")
            java.util.function.Function<Object, Object> unwrap = wrapper -> {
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
