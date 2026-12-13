package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.ArgumentMatchers;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ServiceLoader;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_discoverInterceptors_9_SBTest {

    @Test
    public void testDiscoverInterceptors() throws Exception {
        // ----- prepare mocks for the two service types -----
        ConfigSourceInterceptor mockInterceptor = Mockito.mock(ConfigSourceInterceptor.class);
        ConfigSourceInterceptorFactory mockFactory = Mockito.mock(ConfigSourceInterceptorFactory.class);

        // ServiceLoader for ConfigSourceInterceptor
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigSourceInterceptor> interceptorLoader = (ServiceLoader<ConfigSourceInterceptor>) Mockito.mock(ServiceLoader.class);
        Iterator<ConfigSourceInterceptor> interceptorIter = Collections.singletonList(mockInterceptor).iterator();
        Mockito.when(interceptorLoader.iterator()).thenReturn(interceptorIter);

        // ServiceLoader for ConfigSourceInterceptorFactory
        @SuppressWarnings("unchecked")
        ServiceLoader<ConfigSourceInterceptorFactory> factoryLoader = (ServiceLoader<ConfigSourceInterceptorFactory>) Mockito.mock(ServiceLoader.class);
        Iterator<ConfigSourceInterceptorFactory> factoryIter = Collections.singletonList(mockFactory).iterator();
        Mockito.when(factoryLoader.iterator()).thenReturn(factoryIter);

        // ----- mock static ServiceLoader.load(...) calls -----
        try (MockedStatic<ServiceLoader> mocked = Mockito.mockStatic(ServiceLoader.class)) {
            // use matchers for *both* arguments to avoid InvalidUseOfMatchersException
            mocked.when(() -> ServiceLoader.load(
                    ArgumentMatchers.eq(ConfigSourceInterceptor.class),
                    ArgumentMatchers.any(ClassLoader.class)))
                  .thenReturn(interceptorLoader);

            mocked.when(() -> ServiceLoader.load(
                    ArgumentMatchers.eq(ConfigSourceInterceptorFactory.class),
                    ArgumentMatchers.any(ClassLoader.class)))
                  .thenReturn(factoryLoader);

            // ----- invoke the package‑private discoverInterceptors() method -----
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            Method discoverMethod = SmallRyeConfigBuilder.class.getDeclaredMethod("discoverInterceptors");
            discoverMethod.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Object> interceptors = (List<Object>) discoverMethod.invoke(builder);

            // ----- assertions -----
            assertThat("Two interceptors should be discovered", interceptors, hasSize(2));

            // each element should be an instance of the private inner class InterceptorWithPriority
            Class<?> innerClass = Class.forName("io.smallrye.config.SmallRyeConfigBuilder$InterceptorWithPriority");
            for (Object o : interceptors) {
                assertThat(o, instanceOf(innerClass));
            }
        }
    }
}
