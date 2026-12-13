package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withInterceptors_22_SBTest {

    @Test
    public void testWithInterceptors() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Capture the initial interceptor list size (builder may have defaults)
        List<?> before = (List<?>) getPrivateField(builder, "interceptors");
        int initialSize = before.size();

        // Two mock interceptors to be added
        ConfigSourceInterceptor interceptor1 = Mockito.mock(ConfigSourceInterceptor.class);
        ConfigSourceInterceptor interceptor2 = Mockito.mock(ConfigSourceInterceptor.class);

        // Invoke the method under test
        builder.withInterceptors(interceptor1, interceptor2);

        // Retrieve the interceptor list after the call
        List<?> after = (List<?>) getPrivateField(builder, "interceptors");
        assertEquals("Interceptor list size should increase by 2", initialSize + 2, after.size());

        // The wrapper class used internally by SmallRyeConfigBuilder
        Class<?> wrapperClass = Class.forName("io.smallrye.config.SmallRyeConfigBuilder$InterceptorWithPriority");

        // The two newly added wrappers are at the end of the list
        Object wrapper1 = after.get(initialSize);
        Object wrapper2 = after.get(initialSize + 1);

        // Verify they are instances of the expected wrapper type
        assertTrue("First added element must be an InterceptorWithPriority", wrapperClass.isInstance(wrapper1));
        assertTrue("Second added element must be an InterceptorWithPriority", wrapperClass.isInstance(wrapper2));

        // The wrapper holds the original interceptor in a private field of type ConfigSourceInterceptor.
        // The exact field name may vary between versions, so we locate it dynamically.
        Field innerField = findInterceptorField(wrapperClass);
        assertNotNull("Wrapper should contain a ConfigSourceInterceptor field", innerField);
        innerField.setAccessible(true);

        Object inner1 = innerField.get(wrapper1);
        Object inner2 = innerField.get(wrapper2);

        // Verify that the wrapped interceptors are exactly the ones we supplied
        assertSame("First wrapper should contain the first interceptor", interceptor1, inner1);
        assertSame("Second wrapper should contain the second interceptor", interceptor2, inner2);
    }

    /**
     * Utility to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }

    /**
     * Finds the field inside {@code wrapperClass} that holds the delegated {@link ConfigSourceInterceptor}.
     * The field name may differ across SmallRye Config versions, so we search by type.
     */
    private static Field findInterceptorField(Class<?> wrapperClass) {
        for (Field f : wrapperClass.getDeclaredFields()) {
            if (ConfigSourceInterceptor.class.isAssignableFrom(f.getType())) {
                return f;
            }
        }
        return null;
    }
}
