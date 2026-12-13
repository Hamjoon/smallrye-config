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

        // The wrapper should hold the original interceptor (field named 'interceptor')
        Field innerInterceptorField = wrapperClass.getDeclaredField("interceptor");
        innerInterceptorField.setAccessible(true);
        Object innerInterceptor = innerInterceptorField.get(wrapperInstance);
        assertSame("The wrapped interceptor should be the same instance that was supplied",
                mockInterceptor, innerInterceptor);
    }
}
