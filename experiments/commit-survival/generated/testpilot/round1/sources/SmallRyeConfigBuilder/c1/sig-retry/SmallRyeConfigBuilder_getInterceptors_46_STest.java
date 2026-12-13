package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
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

        // Mock a context required for getInterceptor(...)
        ConfigSourceInterceptorContext mockContext = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Verify that the default list contains a ProfileConfigSourceInterceptor
        boolean hasProfileInterceptor = defaultInterceptors.stream()
                .anyMatch(i -> {
                    // getInterceptor requires a context argument
                    return i.getInterceptor(mockContext) instanceof ProfileConfigSourceInterceptor;
                });
        assertTrue("Default interceptors should contain a ProfileConfigSourceInterceptor", hasProfileInterceptor);

        // Remember the size before adding a custom interceptor
        int sizeBefore = defaultInterceptors.size();

        // Create a mock interceptor factory
        ConfigSourceInterceptorFactory mockFactory = Mockito.mock(ConfigSourceInterceptorFactory.class);
        // The factory's getInterceptor method is called by the builder; we can safely return null for this test
        Mockito.when(mockFactory.getInterceptor(Mockito.any())).thenReturn(null);

        // Register the mock factory with the builder.
        // The current SmallRyeConfigBuilder API uses addInterceptorFactory with a priority argument.
        // Using priority 0 (default) for the test.
        builder.addInterceptorFactory(mockFactory, 0);

        // Retrieve the interceptor list again
        List<SmallRyeConfigBuilder.InterceptorWithPriority> afterInterceptors = builder.getInterceptors();
        assertNotNull("Interceptor list after adding a factory should not be null", afterInterceptors);
        assertEquals("Interceptor list size should increase by one after adding a factory",
                sizeBefore + 1, afterInterceptors.size());

        // Verify that the newly added factory is present in the list by checking the factory reference
        boolean factoryFound = afterInterceptors.stream()
                .anyMatch(i -> {
                    // The InterceptorWithPriority class exposes the factory via getFactory()
                    // (or getInterceptorFactory() depending on the version). Use reflection as a fallback.
                    try {
                        // try the most common method name first
                        java.lang.reflect.Method m = i.getClass().getMethod("getFactory");
                        Object f = m.invoke(i);
                        return f == mockFactory;
                    } catch (NoSuchMethodException e) {
                        // fallback to getInterceptorFactory()
                        try {
                            java.lang.reflect.Method m = i.getClass().getMethod("getInterceptorFactory");
                            Object f = m.invoke(i);
                            return f == mockFactory;
                        } catch (Exception ex) {
                            // If neither method exists, we cannot verify the factory directly.
                            return false;
                        }
                    } catch (Exception e) {
                        return false;
                    }
                });
        assertTrue("The interceptor list should contain the mock factory that was added", factoryFound);
    }
}
