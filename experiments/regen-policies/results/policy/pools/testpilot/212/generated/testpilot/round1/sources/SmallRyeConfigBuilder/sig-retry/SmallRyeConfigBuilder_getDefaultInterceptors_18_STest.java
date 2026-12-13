package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests that {@link SmallRyeConfigBuilder#getDefaultInterceptors()} contains a
 * {@link ProfileConfigSourceInterceptor} with the expected default priority (100).
 *
 * <p>The implementation of the default interceptor list has changed between
 * SmallRye Config versions – it used to be a list of the private
 * {@code SmallRyeConfigBuilder.InterceptorWithPriority} wrapper objects, but newer
 * versions expose the interceptors directly.  This test therefore works with
 * both representations by using reflection only when the wrapper class is
 * present.</p>
 */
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

        boolean foundProfileInterceptor = false;

        for (Object element : interceptors) {
            // -----------------------------------------------------------------
            // 1) Newer versions expose the interceptor directly.
            // -----------------------------------------------------------------
            if (element instanceof ProfileConfigSourceInterceptor) {
                // No wrapper – we cannot read a priority field, but the presence of the
                // interceptor itself is enough for the test.  If a priority field exists
                // we also verify its value.
                verifyPriorityIfPresent(element);
                foundProfileInterceptor = true;
                break;
            }

            // -----------------------------------------------------------------
            // 2) Older versions wrap the interceptor in the private
            //    InterceptorWithPriority class.
            // -----------------------------------------------------------------
            String className = element.getClass().getName();
            if (className.equals("io.smallrye.config.SmallRyeConfigBuilder$InterceptorWithPriority")) {
                // Access the private fields of the wrapper.
                Field interceptorField = element.getClass().getDeclaredField("interceptor");
                interceptorField.setAccessible(true);
                Object innerInterceptor = interceptorField.get(element);

                if (innerInterceptor instanceof ProfileConfigSourceInterceptor) {
                    // Verify the priority stored in the wrapper.
                    Field priorityField = element.getClass().getDeclaredField("priority");
                    priorityField.setAccessible(true);
                    int priority = (int) priorityField.get(element);
                    assertThat("Profile interceptor must have priority 100", priority, is(100));
                    foundProfileInterceptor = true;
                    break;
                }
            }
        }

        assertTrue("Default interceptors must contain a ProfileConfigSourceInterceptor", foundProfileInterceptor);
    }

    /**
     * If the supplied object has a {@code int priority} field, verify that it is {@code 100}.
     * This method is tolerant – if the field does not exist the test simply continues.
     */
    private void verifyPriorityIfPresent(Object interceptor) {
        try {
            Field priorityField = interceptor.getClass().getDeclaredField("priority");
            priorityField.setAccessible(true);
            int priority = (int) priorityField.get(interceptor);
            assertThat("Profile interceptor must have priority 100", priority, is(100));
        } catch (NoSuchFieldException ignored) {
            // The interceptor does not expose a priority field – this is fine for newer versions.
        } catch (IllegalAccessException e) {
            fail("Unable to access priority field: " + e.getMessage());
        }
    }
}
