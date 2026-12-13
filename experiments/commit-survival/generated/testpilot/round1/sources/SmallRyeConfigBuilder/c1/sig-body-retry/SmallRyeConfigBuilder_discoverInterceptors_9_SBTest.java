package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.ServiceLoader;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverInterceptors_9_SBTest {

    @Test
    public void testDiscoverInterceptors() throws Exception {
        // ----- prepare mocks for the two ServiceLoader calls -----
        ConfigSourceInterceptor dummyInterceptor = Mockito.mock(ConfigSourceInterceptor.class);
        ConfigSourceInterceptorFactory dummyFactory = Mockito.mock(ConfigSourceInterceptorFactory.class);

        // ServiceLoader for ConfigSourceInterceptor
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigSourceInterceptor> interceptorLoader = (ServiceLoader<ConfigSourceInterceptor>) Mockito.mock(ServiceLoader.class);
        Iterator<ConfigSourceInterceptor> interceptorIter = Arrays.asList(dummyInterceptor).iterator();
        Mockito.when(interceptorLoader.iterator()).thenReturn(interceptorIter);

        // ServiceLoader for ConfigSourceInterceptorFactory
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigSourceInterceptorFactory> factoryLoader = (ServiceLoader<ConfigSourceInterceptorFactory>) Mockito.mock(ServiceLoader.class);
        Iterator<ConfigSourceInterceptorFactory> factoryIter = Arrays.asList(dummyFactory).iterator();
        Mockito.when(factoryLoader.iterator()).thenReturn(factoryIter);

        // ----- mock the static ServiceLoader.load(...) method -----
        try (MockedStatic<ServiceLoader> mocked = Mockito.mockStatic(ServiceLoader.class)) {
            // Use matchers for *both* arguments; the first argument must also be matched
            mocked.when(() -> ServiceLoader.load(Mockito.eq(ConfigSourceInterceptor.class), Mockito.any(ClassLoader.class)))
                  .thenReturn(interceptorLoader);
            mocked.when(() -> ServiceLoader.load(Mockito.eq(ConfigSourceInterceptorFactory.class), Mockito.any(ClassLoader.class)))
                  .thenReturn(factoryLoader);

            // ----- invoke the package‑private discoverInterceptors() -----
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

            // The method is package‑private, so we need reflection to call it
            java.lang.reflect.Method method = SmallRyeConfigBuilder.class
                    .getDeclaredMethod("discoverInterceptors");
            method.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<?> result = (List<?>) method.invoke(builder);

            // ----- verify the result -----
            // We expect two InterceptorWithPriority entries (one for the interceptor, one for the factory)
            assertEquals("Expected exactly two discovered interceptors", 2, result.size());

            // Verify that each entry wraps the correct mock instance
            boolean foundInterceptor = false;
            boolean foundFactory = false;
            for (Object entry : result) {
                // InterceptorWithPriority is a private static inner class; we inspect its fields via reflection
                java.lang.reflect.Field interceptorField = entry.getClass()
                        .getDeclaredField("interceptor");
                interceptorField.setAccessible(true);
                Object wrapped = interceptorField.get(entry);
                if (wrapped == dummyInterceptor) {
                    foundInterceptor = true;
                } else if (wrapped == dummyFactory) {
                    foundFactory = true;
                }
            }
            assertTrue("The dummy ConfigSourceInterceptor should be present", foundInterceptor);
            assertTrue("The dummy ConfigSourceInterceptorFactory should be present", foundFactory);
        }
    }
}
