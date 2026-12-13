package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config.Priorities;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getDefaultInterceptors_18_SBTest {

    @Test
    public void testGetDefaultInterceptors() throws Exception {
        // Build the configuration builder and obtain the default interceptors list
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<?> rawList = builder.getDefaultInterceptors();

        // The method should return exactly five interceptors
        assertEquals("Expected five default interceptors", 5, rawList.size());

        // Prepare a very permissive mock context – all calls return null / empty iterator
        ConfigSourceInterceptorContext mockContext = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(mockContext.proceed(Mockito.anyString())).thenReturn(null);
        Mockito.when(mockContext.iterateNames()).thenReturn(Collections.emptyIterator());

        // Expected priorities (order is the same as the source code)
        int[] expectedPriorities = new int[] {
                Priorities.LIBRARY + 200,          // Profile interceptor
                Priorities.LIBRARY + 199,          // Relocate interceptor (200 - 1)
                Priorities.LIBRARY + 300,          // Expression interceptor
                Priorities.LIBRARY + 100,          // Secret‑keys interceptor
                Priorities.LIBRARY + 250           // Logging interceptor
        };

        // Expected interceptor implementation classes
        Class<?>[] expectedClasses = new Class<?>[] {
                ProfileConfigSourceInterceptor.class,
                RelocateConfigSourceInterceptor.class,
                ExpressionConfigSourceInterceptor.class,
                SecretKeysConfigSourceInterceptor.class,
                LoggingConfigSourceInterceptor.class
        };

        // Iterate over the interceptors and verify priority and produced interceptor type
        for (int i = 0; i < rawList.size(); i++) {
            Object wrapper = rawList.get(i);
            assertTrue("Element should be InterceptorWithPriority", wrapper instanceof InterceptorWithPriority);
            InterceptorWithPriority iwp = (InterceptorWithPriority) wrapper;

            // ---- priority check (via reflection, as the API does not expose a getter) ----
            Field priorityField = InterceptorWithPriority.class.getDeclaredField("priority");
            priorityField.setAccessible(true);
            int actualPriority = priorityField.getInt(iwp);
            assertEquals("Priority mismatch at index " + i, expectedPriorities[i], actualPriority);

            // ---- factory check (via reflection) ----
            Field factoryField = InterceptorWithPriority.class.getDeclaredField("factory");
            factoryField.setAccessible(true);
            ConfigSourceInterceptorFactory factory = (ConfigSourceInterceptorFactory) factoryField.get(iwp);
            assertNotNull("Factory should not be null at index " + i, factory);

            // ---- interceptor instance type check ----
            ConfigSourceInterceptor interceptor = factory.getInterceptor(mockContext);
            assertNotNull("Interceptor instance should not be null at index " + i, interceptor);
            assertEquals("Interceptor type mismatch at index " + i,
                    expectedClasses[i], interceptor.getClass());
        }
    }
}
