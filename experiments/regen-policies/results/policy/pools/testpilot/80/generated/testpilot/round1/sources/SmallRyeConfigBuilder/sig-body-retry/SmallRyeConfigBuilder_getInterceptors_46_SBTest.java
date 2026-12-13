package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getInterceptors_46_SBTest {

    @Test
    public void testGetInterceptors() {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Capture the initial number of interceptors (the builder may add defaults)
        int initialSize = builder.getInterceptors().size();

        // Create a mock interceptor factory and add it to the builder
        ConfigSourceInterceptorFactory mockFactory = Mockito.mock(ConfigSourceInterceptorFactory.class);
        // The builder API provides an overload that accepts a factory together with a priority.
        // Use priority 0 (the default priority used by the builder when none is supplied).
        builder.addInterceptor(mockFactory, 0);

        // Retrieve the interceptor list after the addition
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();

        // Verify that the size has increased by exactly one
        assertEquals("Interceptor list size should increase by one after adding a factory",
                initialSize + 1, interceptors.size());

        // Verify that the added factory is present in the list.
        // InterceptorWithPriority does not expose the factory directly, so we use reflection.
        boolean found = interceptors.stream().anyMatch(iwp -> {
            try {
                java.lang.reflect.Field factoryField = iwp.getClass().getDeclaredField("factory");
                factoryField.setAccessible(true);
                Object value = factoryField.get(iwp);
                return value == mockFactory;
            } catch (Exception e) {
                // If reflection fails, treat as not found
                return false;
            }
        });

        assertTrue("The mock interceptor factory should be present in the interceptor list", found);
    }
}
