package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getDefaultInterceptors_15_STest {

    @Test
    public void testGetDefaultInterceptors() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Obtain the default interceptors list
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();

        // Basic sanity checks
        assertNotNull("The interceptor list must not be null", interceptors);
        assertFalse("The interceptor list must contain at least one element", interceptors.isEmpty());

        // Verify that the list contains the ProfileConfigSourceInterceptor factory
        // The InterceptorWithPriority class does not expose a getter for the factory,
        // but the field is package‑private, so we can access it directly from the same package.
        boolean containsProfileInterceptor = interceptors.stream()
                .anyMatch(i -> i.factory.getClass().getSimpleName()
                        .equals(ProfileConfigSourceInterceptor.class.getSimpleName()));

        assertTrue("Default interceptors should include ProfileConfigSourceInterceptor", containsProfileInterceptor);
    }
}
