package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withInterceptors_25_SBTest {

    @Test
    public void testWithInterceptors() throws Exception {
        // Create two mock interceptors
        ConfigSourceInterceptor interceptor1 = Mockito.mock(ConfigSourceInterceptor.class);
        ConfigSourceInterceptor interceptor2 = Mockito.mock(ConfigSourceInterceptor.class);

        // Build a config builder and add the interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withInterceptors(interceptor1, interceptor2);

        // Access the private 'interceptors' field of SmallRyeConfigBuilder
        Field interceptorsField = SmallRyeConfigBuilder.class.getDeclaredField("interceptors");
        interceptorsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> interceptorWrappers = (List<Object>) interceptorsField.get(builder);

        // Verify that exactly two wrappers have been added
        assertEquals("Builder should contain exactly two interceptor wrappers", 2, interceptorWrappers.size());

        // The wrapper class is a private static inner class named InterceptorWithPriority
        Class<?> wrapperClass = Class.forName("io.smallrye.config.SmallRyeConfigBuilder$InterceptorWithPriority");
        assertTrue("Wrapper must be of type InterceptorWithPriority",
                wrapperClass.isInstance(interceptorWrappers.get(0)));
        assertTrue("Wrapper must be of type InterceptorWithPriority",
                wrapperClass.isInstance(interceptorWrappers.get(1)));

        // Each wrapper should hold the original interceptor instance
        Field innerInterceptorField;
        try {
            // The field name in the source is 'interceptor'
            innerInterceptorField = wrapperClass.getDeclaredField("interceptor");
        } catch (NoSuchFieldException e) {
            // Fallback to 'delegate' if the source uses a different name
            innerInterceptorField = wrapperClass.getDeclaredField("delegate");
        }
        innerInterceptorField.setAccessible(true);

        Object wrapped1 = innerInterceptorField.get(interceptorWrappers.get(0));
        Object wrapped2 = innerInterceptorField.get(interceptorWrappers.get(1));

        assertSame("First wrapper should contain the first interceptor", interceptor1, wrapped1);
        assertSame("Second wrapper should contain the second interceptor", interceptor2, wrapped2);
    }
}
