package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_getDefaultInterceptors_15_SBTest {

    @Test
    public void testGetDefaultInterceptors() {
        // Create a builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Retrieve the default interceptors list
        List<InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();

        // The builder should provide exactly six default interceptors
        assertThat("Number of default interceptors", interceptors, hasSize(6));

        // Prepare a very permissive mock context – all calls return null / empty iterator
        ConfigSourceInterceptorContext mockContext = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(mockContext.proceed(Mockito.anyString())).thenReturn(null);
        Mockito.when(mockContext.iterateNames()).thenReturn(Collections.emptyIterator());

        // Verify that each interceptor factory can create a non‑null interceptor instance
        for (int i = 0; i < interceptors.size(); i++) {
            InterceptorWithPriority iwp = interceptors.get(i);
            // The factory must be present
            ConfigSourceInterceptorFactory factory = iwp.getFactory();
            assertNotNull("Factory at index " + i + " should not be null", factory);

            // The created interceptor should not be null (even if it does nothing)
            ConfigSourceInterceptor interceptor = factory.getInterceptor(mockContext);
            assertNotNull("Interceptor created by factory at index " + i + " should not be null", interceptor);
        }

        // Spot‑check the priorities of the first and last interceptors to ensure they match the source code
        // (LIBRARY is 1000 in the SmallRyeConfig implementation, but we only need relative ordering)
        int firstPriority = interceptors.get(0).getPriority().orElse(-1);
        int lastPriority = interceptors.get(5).getPriority().orElse(-1);
        assertTrue("First interceptor should have a lower priority value than the last one",
                firstPriority < lastPriority);
    }
}
