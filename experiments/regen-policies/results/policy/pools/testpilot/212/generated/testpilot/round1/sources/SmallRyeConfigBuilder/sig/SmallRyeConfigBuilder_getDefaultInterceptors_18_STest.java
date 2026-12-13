package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import java.util.List;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_getDefaultInterceptors_18_STest {

    @Test
    public void testGetDefaultInterceptors() throws Exception {
        // Build a fresh builder – the default interceptors are added in the constructor.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The method under test.
        List<?> interceptors = builder.getDefaultInterceptors();

        // Basic sanity checks.
        assertNotNull("The interceptor list must not be null", interceptors);
        assertFalse("The interceptor list must contain at least one element", interceptors.isEmpty());

        // The concrete type is SmallRyeConfigBuilder.InterceptorWithPriority.
        Class<?> iwpClass = Class.forName("io.smallrye.config.SmallRyeConfigBuilder$InterceptorWithPriority");
        Field interceptorField = iwpClass.getDeclaredField("interceptor");
        interceptorField.setAccessible(true);
        Field priorityField = iwpClass.getDeclaredField("priority");
        priorityField.setAccessible(true);

        // Look for the ProfileConfigSourceInterceptor with the expected priority (100).
        boolean foundProfileInterceptor = false;
        for (Object iwp : interceptors) {
            Object interceptor = interceptorField.get(iwp);
            int priority = (int) priorityField.get(iwp);

            if (interceptor instanceof ProfileConfigSourceInterceptor) {
                // The default priority for the profile interceptor is defined in SmallRyeConfigBuilder
                // (see source – it is 100). Verify that the builder respects that value.
                assertThat("Profile interceptor must have priority 100", priority, is(100));
                foundProfileInterceptor = true;
                break;
            }
        }

        assertTrue("Default interceptors must contain a ProfileConfigSourceInterceptor", foundProfileInterceptor);
    }
}
