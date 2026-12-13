package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getProperties_13_SBTest {

    // ----------------------------------------------------------------------
    // Test interface used to exercise ConfigMappingInterface#getProperties
    // ----------------------------------------------------------------------
    interface TestConfig {
        // valid abstract methods
        String validA();

        int validB();

        // invalid – has a parameter
        String invalidParam(String p);

        // invalid – returns void
        void invalidVoid();

        // static method (not abstract)
        static String staticMethod() {
            return "";
        }

        // default method (not abstract)
        default String defaultMethod() {
            return "";
        }
    }

    @Test
    public void testGetProperties() throws Exception {
        // --------------------------------------------------------------
        // 1. Normal case – only valid abstract methods are supplied.
        // --------------------------------------------------------------
        Method[] validMethods = new Method[] {
                TestConfig.class.getMethod("validA"),
                TestConfig.class.getMethod("validB")
        };

        Method getProps = ConfigMappingInterface.class
                .getDeclaredMethod("getProperties", Method[].class, int.class, int.class);
        getProps.setAccessible(true);

        Object result = getProps.invoke(null, validMethods, 0, 0);
        assertNotNull("Result must not be null", result);
        assertTrue("Result must be an array", result.getClass().isArray());

        Object[] properties = (Object[]) result;
        assertEquals("Exactly two Property objects should be returned", 2, properties.length);

        // Verify that the returned Property objects correspond to the supplied methods
        // (the Property class stores the originating Method – we check via reflection)
        Method methodField = properties[0].getClass().getDeclaredMethod("getMethod");
        methodField.setAccessible(true);
        Method returnedMethod0 = (Method) methodField.invoke(properties[0]);
        Method returnedMethod1 = (Method) methodField.invoke(properties[1]);

        // Order is the same as the order we passed in
        assertEquals("First property should correspond to validA()", validMethods[0], returnedMethod0);
        assertEquals("Second property should correspond to validB()", validMethods[1], returnedMethod1);

        // --------------------------------------------------------------
        // 2. Error case – a method with a parameter should cause an exception.
        // --------------------------------------------------------------
        Method[] mixedMethods = new Method[] {
                TestConfig.class.getMethod("invalidParam", String.class), // will trigger exception
                TestConfig.class.getMethod("validA")
        };

        try {
            getProps.invoke(null, mixedMethods, 0, 0);
            fail("Expected IllegalArgumentException because a method has parameters");
        } catch (Exception e) {
            // InvocationTargetException wraps the actual exception thrown by the target method
            Throwable cause = e.getCause();
            assertTrue("Cause must be IllegalArgumentException",
                    cause instanceof IllegalArgumentException);
            assertEquals("Void config methods are not allowed",
                    "Configuration methods cannot accept parameters", cause.getMessage());
        }

        // --------------------------------------------------------------
        // 3. Additional sanity – methods that are static, default or void
        //    are simply ignored (no exception, they are not part of the result).
        // --------------------------------------------------------------
        Method[] allMethods = TestConfig.class.getDeclaredMethods(); // includes every method
        // invoke with the full set; the method should skip the illegal ones and only
        // return the two valid abstract methods.
        Object allResult = getProps.invoke(null, allMethods, 0, 0);
        Object[] allProperties = (Object[]) allResult;
        assertEquals("Only the two valid abstract methods should survive filtering", 2, allProperties.length);
    }
}
