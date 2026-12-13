package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_getInterceptors_47_SBTest {

    @Test
    public void testGetInterceptors() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Capture the initial number of interceptors (normally zero)
        int initialSize = builder.getInterceptors().size();

        // Add a mock interceptor factory – the correct method name is addInterceptorFactory
        ConfigSourceInterceptorFactory mockFactory = Mockito.mock(ConfigSourceInterceptorFactory.class);
        builder.addInterceptorFactory(mockFactory);

        // Retrieve the interceptor list after the addition
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();

        // Verify that the size increased by one
        assertThat(interceptors, hasSize(initialSize + 1));

        // The newly added interceptor should be the last element in the list
        SmallRyeConfigBuilder.InterceptorWithPriority last = interceptors.get(interceptors.size() - 1);

        // Use reflection to obtain the underlying factory stored inside InterceptorWithPriority
        Field interceptorField = last.getClass().getDeclaredField("interceptor");
        interceptorField.setAccessible(true);
        Object storedFactory = interceptorField.get(last);

        // The stored factory must be the same mock we added
        assertSame("The interceptor stored in the builder must be the one that was added",
                mockFactory, storedFactory);
    }
}
