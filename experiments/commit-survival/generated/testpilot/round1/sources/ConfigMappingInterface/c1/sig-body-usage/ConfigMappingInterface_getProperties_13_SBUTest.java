package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link ConfigMappingInterface#getProperties(Method[], int, int)}.
 */
public class ConfigMappingInterface_getProperties_13_SBUTest {

    // ----------------------------------------------------------------------
    // Helper interfaces used for the test
    // ----------------------------------------------------------------------
    interface ValidConfig {
        String foo();

        int bar();
    }

    interface InvalidConfig {
        // Void return type – should trigger IllegalArgumentException
        void bad();

        // Method with parameters – should also trigger IllegalArgumentException
        String withParam(String p);
    }

    @Test
    public void testGetProperties() throws Exception {
        // --------------------------------------------------------------
        // 1) Happy path – only valid abstract, public, non‑void methods
        // --------------------------------------------------------------
        Method[] validMethods = ValidConfig.class.getDeclaredMethods();
        // invoke the package‑private static method
        ConfigMappingInterface.Property[] props = ConfigMappingInterface.getProperties(validMethods, 0, 0);

        assertNotNull("Returned property array must not be null", props);
        assertEquals("There should be a Property for each valid method", validMethods.length, props.length);
        for (ConfigMappingInterface.Property p : props) {
            assertNotNull("Each Property element must be non‑null", p);
        }

        // --------------------------------------------------------------
        // 2) Error path – method with void return type should cause exception
        // --------------------------------------------------------------
        Method[] invalidMethods = InvalidConfig.class.getDeclaredMethods();
        try {
            ConfigMappingInterface.getProperties(invalidMethods, 0, 0);
            fail("Expected IllegalArgumentException because a method has an illegal signature");
        } catch (IllegalArgumentException expected) {
            // expected – verify the message mentions the problem
            String msg = expected.getMessage();
            assertTrue("Exception message should mention void return type or parameters",
                    msg.contains("Void") || msg.contains("parameters"));
        }
    }
}
