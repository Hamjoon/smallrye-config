package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import io.smallrye.config._private.ConfigLogging;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SecuritySupport_setAccessible_2_SBTest {

    @Test
    public void testSetAccessible() throws Exception {
        // A simple class with a private field to act as the AccessibleObject
        class Dummy {
            private String secret;
        }

        // Obtain the private field via reflection
        Field field = Dummy.class.getDeclaredField("secret");

        // Pre‑condition: the field should not be accessible
        assertFalse("Field should initially be non‑accessible", field.isAccessible());

        // Invoke the method under test
        SecuritySupport.setAccessible(field, true);

        // Post‑condition: the field must now be accessible
        assertTrue("Field should be made accessible by SecuritySupport.setAccessible", field.isAccessible());
    }
}
