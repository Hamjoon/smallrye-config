package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getInterceptors_46_STest {

    @Test
    public void testGetInterceptors() {
        // Create a builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify that the initial list is not null (it contains the default interceptors)
        List<SmallRyeConfigBuilder.InterceptorWithPriority> initial = builder.getInterceptors();
        assertNotNull("Initial interceptor list must not be null", initial);
        int initialSize = initial.size();

        // Add a custom interceptor (the API only provides addInterceptor(factory) – no explicit priority)
        ConfigSourceInterceptorFactory customFactory = Mockito.mock(ConfigSourceInterceptorFactory.class);
        builder.addInterceptor(customFactory);

        // Retrieve the interceptor list again
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();
        assertNotNull("Interceptor list after adding must not be null", interceptors);
        assertFalse("Interceptor list should contain at least one element", interceptors.isEmpty());

        // Verify that the list grew by one element
        assertEquals("Interceptor list size should increase by one after adding", initialSize + 1, interceptors.size());

        // Verify that the newly added interceptor is present.
        // Since InterceptorWithPriority does not expose a public getter for the factory,
        // we check that at least one element in the list is the same instance we added
        // by using reference equality on the internal field via reflection.
        boolean found = interceptors.stream().anyMatch(iwp -> {
            try {
                java.lang.reflect.Field factoryField = iwp.getClass().getDeclaredField("factory");
                factoryField.setAccessible(true);
                Object factory = factoryField.get(iwp);
                return factory == customFactory;
            } catch (NoSuchFieldException | IllegalAccessException e) {
                // If reflection fails, treat as not found
                return false;
            }
        });

        assertTrue("Custom interceptor should be present in the list", found);
    }
}
