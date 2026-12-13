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

        // Add a custom interceptor with a known priority
        ConfigSourceInterceptorFactory customFactory = Mockito.mock(ConfigSourceInterceptorFactory.class);
        int customPriority = 123;
        builder.addInterceptor(customFactory, customPriority);

        // Retrieve the interceptor list again
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();
        assertNotNull("Interceptor list after adding must not be null", interceptors);
        assertFalse("Interceptor list should contain at least one element", interceptors.isEmpty());

        // Check that the custom interceptor is present with the correct priority
        boolean found = interceptors.stream()
                .anyMatch(iwp -> iwp.getFactory() == customFactory && iwp.getPriority() == customPriority);
        assertTrue("Custom interceptor should be present with the specified priority", found);
    }
}
