package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getDefaultInterceptors_18_STest {

    @Test
    public void testGetDefaultInterceptors() {
        // Create a fresh builder – the default interceptors are added during construction.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Retrieve the list of default interceptors.
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();

        // The list must be non‑null and contain at least the profile interceptor.
        assertNotNull("The default interceptor list must not be null", interceptors);
        assertFalse("The default interceptor list must not be empty", interceptors.isEmpty());

        // Verify that a ProfileConfigSourceInterceptor is present.
        boolean hasProfileInterceptor = interceptors.stream()
                .anyMatch(i -> i.getInterceptor() instanceof ProfileConfigSourceInterceptor);
        assertTrue("Default interceptors should contain a ProfileConfigSourceInterceptor", hasProfileInterceptor);

        // All entries must have a non‑negative priority.
        interceptors.forEach(i -> {
            int priority = i.getPriority();
            assertTrue("Interceptor priority must be non‑negative, but was " + priority, priority >= 0);
        });

        // The list should be ordered by descending priority (higher priority first).
        for (int idx = 0; idx < interceptors.size() - 1; idx++) {
            int current = interceptors.get(idx).getPriority();
            int next = interceptors.get(idx + 1).getPriority();
            assertTrue("Interceptors must be ordered by descending priority", current >= next);
        }
    }
}
