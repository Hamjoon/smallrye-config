package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SecuritySupport#setAccessible(java.lang.reflect.AccessibleObject, boolean)}.
 */
public class SecuritySupport_setAccessible_2_STest {

    @Test
    public void testSetAccessible() throws Exception {
        // a simple class with a private field we can reflect on
        class Dummy {
            private String secret = "hidden";
        }

        // obtain the private field
        Field field = Dummy.class.getDeclaredField("secret");

        // initially the field must not be accessible
        assertFalse("Field should start as not accessible", field.isAccessible());

        // make it accessible via the method under test
        SecuritySupport.setAccessible(field, true);
        assertTrue("Field should be accessible after setAccessible(true)", field.isAccessible());

        // now revert accessibility
        SecuritySupport.setAccessible(field, false);
        assertFalse("Field should not be accessible after setAccessible(false)", field.isAccessible());
    }
}
