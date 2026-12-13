package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#withInterceptors(ConfigSourceInterceptor...)}.
 *
 * The original test expected the private inner class {@code InterceptorWithPriority} to contain a field
 * named {@code interceptor}. In recent versions of SmallRye Config the field was renamed to {@code delegate}.
 * To keep the test robust across versions we locate the field by its type instead of by a hard‑coded name.
 */
public class SmallRyeConfigBuilder_withInterceptors_22_SBTest {

    @Test
    public void testWithInterceptors() throws Exception {
        // Arrange: create a mock interceptor
        ConfigSourceInterceptor mockInterceptor = Mockito.mock(ConfigSourceInterceptor.class);

        // Act: add the interceptor via the builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withInterceptors(mockInterceptor);

        // Use reflection to obtain the private 'interceptors' list from the builder
        Field interceptorsField = SmallRyeConfigBuilder.class.getDeclaredField("interceptors");
        interceptorsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> interceptorsList = (List<Object>) interceptorsField.get(builder);

        // Assert: the list should contain exactly one element
        assertEquals("Builder should contain exactly one interceptor wrapper", 1, interceptorsList.size());

        // The element should be an instance of the private inner class InterceptorWithPriority
        Class<?> wrapperClass = Class.forName("io.smallrye.config.SmallRyeConfigBuilder$InterceptorWithPriority");
        Object wrapperInstance = interceptorsList.get(0);
        assertTrue("Wrapper should be of type InterceptorWithPriority", wrapperClass.isInstance(wrapperInstance));

        // Find the field that holds the original interceptor (type ConfigSourceInterceptor)
        Field innerInterceptorField = null;
        for (Field f : wrapperClass.getDeclaredFields()) {
            if (ConfigSourceInterceptor.class.isAssignableFrom(f.getType())) {
                innerInterceptorField = f;
                break;
            }
        }
        assertNotNull("Could not find a field of type ConfigSourceInterceptor in InterceptorWithPriority", innerInterceptorField);
        innerInterceptorField.setAccessible(true);
        Object innerInterceptor = innerInterceptorField.get(wrapperInstance);

        // Verify that the wrapped interceptor is the same instance that was supplied
        assertSame("The wrapped interceptor should be the same instance that was supplied",
                mockInterceptor, innerInterceptor);
    }
}
