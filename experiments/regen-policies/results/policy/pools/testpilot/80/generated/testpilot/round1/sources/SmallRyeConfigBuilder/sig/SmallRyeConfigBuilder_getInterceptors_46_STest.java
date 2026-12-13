package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfigBuilder#getInterceptors()}.
 */
public class SmallRyeConfigBuilder_getInterceptors_46_STest {

    @Test
    public void testGetInterceptors() {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The list must never be null
        assertNotNull("Interceptor list should not be null", builder.getInterceptors());

        // Capture the initial size (default interceptors that the builder registers)
        int initialSize = builder.getInterceptors().size();

        // Create a mock interceptor factory and register it with a custom priority
        ConfigSourceInterceptorFactory mockFactory = Mockito.mock(ConfigSourceInterceptorFactory.class);
        int customPriority = 123;
        builder.addInterceptorFactory(mockFactory, customPriority);

        // Retrieve the list again and verify that the custom interceptor was added
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();
        assertEquals("Interceptor list size should increase by one after adding a custom interceptor",
                initialSize + 1, interceptors.size());

        // Locate the added interceptor in the list
        SmallRyeConfigBuilder.InterceptorWithPriority added = null;
        for (SmallRyeConfigBuilder.InterceptorWithPriority i : interceptors) {
            if (i.getFactory() == mockFactory) {
                added = i;
                break;
            }
        }

        assertNotNull("Custom interceptor should be present in the list", added);
        assertEquals("Custom interceptor should retain the priority it was added with",
                customPriority, added.getPriority());
    }
}
