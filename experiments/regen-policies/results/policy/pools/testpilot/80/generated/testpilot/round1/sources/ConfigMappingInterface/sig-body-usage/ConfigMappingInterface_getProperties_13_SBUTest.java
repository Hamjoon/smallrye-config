package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link ConfigMappingInterface#getProperties(Method[], int, int)}.
 */
public class ConfigMappingInterface_getProperties_13_SBUTest {

    // -----------------------------------------------------------------------
    // Helper interfaces used only for the test
    // -----------------------------------------------------------------------
    interface ValidConfig {
        String name();          // abstract, public, no params, non‑void
        int count();            // abstract, public, no params, non‑void
        default String ignoredDefault() { return ""; } // not abstract → ignored
        static String ignoredStatic() { return ""; }   // static → ignored
    }

    interface InvalidConfig {
        String ok();                     // valid
        String withParam(String p);     // has a parameter → should trigger exception
    }

    interface EmptyConfig {
        // no methods
    }

    @Test
    public void testGetProperties() throws Exception {
        // ---------------------------------------------------------------
        // 1. Normal case – only abstract, parameter‑less, non‑void methods
        // ---------------------------------------------------------------
        Method[] validMethods = ValidConfig.class.getDeclaredMethods();
        Property[] validProps = ConfigMappingInterface.getProperties(validMethods, 0, 0);
        // Expect exactly two properties (name, count)
        assertNotNull("Result must not be null", validProps);
        assertEquals("There should be two properties", 2, validProps.length);

        // Verify that each Property refers to the correct Method
        for (Property p : validProps) {
            // Property class has a getMethod() accessor – use reflection to stay safe
            Method m = (Method) p.getClass().getMethod("getMethod").invoke(p);
            assertNotNull("Property method must not be null", m);
            // The method must belong to ValidConfig and be either name() or count()
            assertTrue("Method should be declared in ValidConfig",
                    m.getDeclaringClass() == ValidConfig.class);
            assertTrue("Unexpected method name: " + m.getName(),
                    m.getName().equals("name") || m.getName().equals("count"));
        }

        // ---------------------------------------------------------------
        // 2. No valid methods – should return an empty array (NO_PROPERTIES)
        // ---------------------------------------------------------------
        Method[] emptyMethods = EmptyConfig.class.getDeclaredMethods(); // length == 0
        Property[] emptyProps = ConfigMappingInterface.getProperties(emptyMethods, 0, 0);
        assertNotNull("Result must not be null for empty input", emptyProps);
        assertEquals("Empty config must yield zero properties", 0, emptyProps.length);

        // ---------------------------------------------------------------
        // 3. Invalid method – having a parameter must cause IllegalArgumentException
        // ---------------------------------------------------------------
        Method[] invalidMethods = InvalidConfig.class.getDeclaredMethods();
        try {
            ConfigMappingInterface.getProperties(invalidMethods, 0, 0);
            fail("Expected IllegalArgumentException because a method has parameters");
        } catch (IllegalArgumentException e) {
            // The message defined in the source code contains this exact phrase
            assertThat(e.getMessage(),
                    Matchers.containsString("Configuration methods cannot accept parameters"));
        }

        // ---------------------------------------------------------------
        // 4. Verify that static or default methods are simply ignored (not an exception)
        // ---------------------------------------------------------------
        // The ValidConfig already contains a static and a default method.
        // Ensure they are not present in the resulting Property array.
        for (Property p : validProps) {
            Method m = (Method) p.getClass().getMethod("getMethod").invoke(p);
            assertFalse("Static methods must be ignored",
                    Modifier.isStatic(m.getModifiers()));
            assertFalse("Default methods must be ignored",
                    m.isDefault());
        }
    }
}
