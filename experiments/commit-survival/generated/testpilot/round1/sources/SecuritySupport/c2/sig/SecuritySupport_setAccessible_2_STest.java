package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import io.smallrye.config._private.ConfigLogging;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * Tests for {@link SecuritySupport#setAccessible(java.lang.reflect.AccessibleObject, boolean)}.
 */
public class SecuritySupport_setAccessible_2_STest {

    // a dummy method and field to obtain reflection objects
    private static class Dummy {
        private void hiddenMethod() {}
        private String hiddenField;
    }

    @Test
    public void testSetAccessible() throws Exception {
        // obtain a Method and a Field that are initially not accessible
        Method method = Dummy.class.getDeclaredMethod("hiddenMethod");
        Field field = Dummy.class.getDeclaredField("hiddenField");

        // sanity check – they should not be accessible before we invoke the helper
        assertFalse("Method should not be accessible initially", method.isAccessible());
        assertFalse("Field should not be accessible initially", field.isAccessible());

        // make them accessible using the SecuritySupport utility
        SecuritySupport.setAccessible(method, true);
        SecuritySupport.setAccessible(field, true);

        // after the call they must be accessible
        assertTrue("Method should be accessible after setAccessible(true)", method.isAccessible());
        assertTrue("Field should be accessible after setAccessible(true)", field.isAccessible());

        // now reset the flag to false and verify the change
        SecuritySupport.setAccessible(method, false);
        SecuritySupport.setAccessible(field, false);

        assertFalse("Method should not be accessible after setAccessible(false)", method.isAccessible());
        assertFalse("Field should not be accessible after setAccessible(false)", field.isAccessible());
    }
}
