package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getInterceptors_46_SBTest {

    @Test
    public void testGetInterceptors() {
        // Create a fresh builder – it should be populated with the default interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Retrieve the interceptor list via the public API
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();

        // Basic sanity checks
        assertNotNull("Interceptor list must not be null", interceptors);
        assertFalse("Interceptor list must contain at least one element", interceptors.isEmpty());

        // The default configuration must contain a ProfileConfigSourceInterceptor
        boolean hasProfileInterceptor = interceptors.stream()
                .anyMatch(iwp -> iwp.getInterceptor() instanceof ProfileConfigSourceInterceptor);

        assertTrue("Default interceptors should include ProfileConfigSourceInterceptor", hasProfileInterceptor);
    }
}
