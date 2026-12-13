package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#getInterceptors()}.
 */
public class SmallRyeConfigBuilder_getInterceptors_46_STest {

    @Test
    public void testGetInterceptors() {
        // Create a builder with the default configuration
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The default list must be non‑null and contain at least the profile interceptor
        List<SmallRyeConfigBuilder.InterceptorWithPriority> defaultInterceptors = builder.getInterceptors();
        assertNotNull("Default interceptor list should not be null", defaultInterceptors);
        assertFalse("Default interceptor list should contain at least one interceptor", defaultInterceptors.isEmpty());

        // Verify that the default list contains a ProfileConfigSourceInterceptor
        boolean hasProfileInterceptor = defaultInterceptors.stream()
                .anyMatch(i -> i.getInterceptor() instanceof ProfileConfigSourceInterceptor);
        assertTrue("Default interceptors should contain a ProfileConfigSourceInterceptor", hasProfileInterceptor);

        // Remember the size before adding a custom interceptor
        int sizeBefore = defaultInterceptors.size();

        // Create a mock interceptor factory
        ConfigSourceInterceptorFactory mockFactory = Mockito.mock(ConfigSourceInterceptorFactory.class);
        // The factory's getInterceptor method is called by the builder; we can safely return null for this test
        Mockito.when(mockFactory.getInterceptor(Mockito.any())).thenReturn(null);

        // Register the mock factory with the builder
        builder.addInterceptorFactory(mockFactory);

        // Retrieve the interceptor list again
        List<SmallRyeConfigBuilder.InterceptorWithPriority> afterInterceptors = builder.getInterceptors();
        assertNotNull("Interceptor list after adding a factory should not be null", afterInterceptors);
        assertEquals("Interceptor list size should increase by one after adding a factory",
                sizeBefore + 1, afterInterceptors.size());

        // Verify that the newly added factory is present in the list
        boolean factoryFound = afterInterceptors.stream()
                .anyMatch(i -> i.getFactory() == mockFactory);
        assertTrue("The interceptor list should contain the mock factory that was added", factoryFound);
    }
}
