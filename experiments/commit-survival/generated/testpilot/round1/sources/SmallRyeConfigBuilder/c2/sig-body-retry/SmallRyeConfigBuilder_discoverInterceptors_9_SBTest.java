package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;
import java.util.ServiceLoader;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverInterceptors_9_SBTest {

    @Test
    public void testDiscoverInterceptors() {
        // Create a builder instance – the test class is in the same package,
        // so the package‑private discoverInterceptors() method is accessible.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Mock the ServiceLoader static calls.
        try (MockedStatic<ServiceLoader> mocked = Mockito.mockStatic(ServiceLoader.class)) {

            // Mock ConfigSourceInterceptor loader.
            ServiceLoader<ConfigSourceInterceptor> interceptorLoader = Mockito.mock(ServiceLoader.class);
            ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class);
            Mockito.when(interceptorLoader.iterator())
                    .thenReturn(Collections.singleton(interceptor).iterator());

            // Mock ConfigSourceInterceptorFactory loader.
            ServiceLoader<ConfigSourceInterceptorFactory> factoryLoader = Mockito.mock(ServiceLoader.class);
            ConfigSourceInterceptorFactory factory = Mockito.mock(ConfigSourceInterceptorFactory.class);
            Mockito.when(factoryLoader.iterator())
                    .thenReturn(Collections.singleton(factory).iterator());

            // Stub the ServiceLoader.load calls used inside discoverInterceptors().
            // When using argument matchers, all arguments must be supplied by matchers.
            mocked.when(() -> ServiceLoader.load(Mockito.eq(ConfigSourceInterceptor.class),
                                                Mockito.any(ClassLoader.class)))
                    .thenReturn(interceptorLoader);
            mocked.when(() -> ServiceLoader.load(Mockito.eq(ConfigSourceInterceptorFactory.class),
                                                Mockito.any(ClassLoader.class)))
                    .thenReturn(factoryLoader);

            // Invoke the method under test.
            List<?> interceptors = builder.discoverInterceptors();

            // Verify that both the interceptor and the factory were discovered.
            assertThat(interceptors, hasSize(2));
            // Both entries should be instances of the inner class SmallRyeConfigBuilder.InterceptorWithPriority.
            assertThat(interceptors.get(0).getClass().getName(),
                    equalTo(SmallRyeConfigBuilder.InterceptorWithPriority.class.getName()));
            assertThat(interceptors.get(1).getClass().getName(),
                    equalTo(SmallRyeConfigBuilder.InterceptorWithPriority.class.getName()));
        }
    }
}
