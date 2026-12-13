package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_discoverInterceptors_9_STest {

    @Test
    public void testDiscoverInterceptors() throws Exception {
        // Create a builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Mock a ConfigSourceInterceptor and its factory
        ConfigSourceInterceptor mockInterceptor = Mockito.mock(ConfigSourceInterceptor.class);
        ConfigSourceInterceptorFactory mockFactory = Mockito.mock(ConfigSourceInterceptorFactory.class);
        Mockito.when(mockFactory.getConfigSourceInterceptor(Mockito.any(ConfigSourceInterceptorContext.class)))
               .thenReturn(mockInterceptor);

        // Register the mock factory with the builder
        builder.addConfigSourceInterceptorFactory(mockFactory);

        // Invoke the package‑private discoverInterceptors() method
        List<?> interceptors = builder.discoverInterceptors();

        // Verify that the list is not empty (default interceptors are always added)
        assertFalse("The discovered interceptors list should not be empty", interceptors.isEmpty());

        // Check that our mock interceptor is present in the discovered list
        boolean foundMock = false;
        boolean foundProfile = false;
        for (Object wrapper : interceptors) {
            // The wrapper type is SmallRyeConfigBuilder.InterceptorWithPriority
            Field interceptorField = wrapper.getClass().getDeclaredField("interceptor");
            interceptorField.setAccessible(true);
            Object interceptorInstance = interceptorField.get(wrapper);

            if (interceptorInstance == mockInterceptor) {
                foundMock = true;
            }
            if (interceptorInstance instanceof ProfileConfigSourceInterceptor) {
                foundProfile = true;
            }
        }

        assertTrue("The mock interceptor should be discovered", foundMock);
        assertTrue("The default ProfileConfigSourceInterceptor should be discovered", foundProfile);
    }
}
