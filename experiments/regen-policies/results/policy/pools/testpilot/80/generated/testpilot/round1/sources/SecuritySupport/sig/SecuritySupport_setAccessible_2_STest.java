package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SecuritySupport_setAccessible_2_STest {

    // A simple class with a private method that we will try to make accessible via SecuritySupport
    private static class Dummy {
        private void secret() {
        }
    }

    @Test
    public void testSetAccessible() throws Exception {
        // Obtain the private method via reflection
        Method privateMethod = Dummy.class.getDeclaredMethod("secret");

        // By default the method should not be accessible
        assertFalse("Method should initially be not accessible", privateMethod.isAccessible());

        // Use the SecuritySupport utility to make it accessible
        SecuritySupport.setAccessible(privateMethod, true);
        assertTrue("Method should be accessible after setAccessible(true)", privateMethod.isAccessible());

        // Now set it back to non‑accessible
        SecuritySupport.setAccessible(privateMethod, false);
        assertFalse("Method should be non‑accessible after setAccessible(false)", privateMethod.isAccessible());
    }
}
