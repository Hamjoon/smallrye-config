package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Tests the {@link ConfigMappingInterface#getToStringMethod()} method.
 */
public class ConfigMappingInterface_getToStringMethod_9_SBTest {

    @Test
    public void testGetToStringMethod() throws Exception {
        /* -------------------------------------------------------------
         *  Obtain the nested ToStringMethod type via reflection.
         *  It is not visible to the test code (private), therefore we
         *  cannot refer to it directly.  Using reflection we can still
         *  retrieve its enum constants and compare them.
         * ------------------------------------------------------------- */
        Class<?> toStringMethodClass = null;
        for (Class<?> inner : ConfigMappingInterface.class.getDeclaredClasses()) {
            if ("ToStringMethod".equals(inner.getSimpleName())) {
                toStringMethodClass = inner;
                break;
            }
        }
        assertNotNull("Nested type ToStringMethod should exist", toStringMethodClass);
        assertTrue("ToStringMethod must be an enum", toStringMethodClass.isEnum());

        Object[] enumConstants = toStringMethodClass.getEnumConstants();
        assertTrue("ToStringMethod enum should have at least one constant", enumConstants.length > 0);
        Object expected = enumConstants[0]; // pick the first constant

        /* -------------------------------------------------------------
         *  Find a constructor of ConfigMappingInterface and build the
         *  argument list, inserting the expected enum constant where the
         *  parameter type matches the ToStringMethod enum.
         * ------------------------------------------------------------- */
        Constructor<?>[] constructors = ConfigMappingInterface.class.getDeclaredConstructors();
        assertTrue("ConfigMappingInterface should have at least one constructor", constructors.length > 0);
        Constructor<?> ctor = constructors[0];
        ctor.setAccessible(true);

        Class<?>[] paramTypes = ctor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            if (paramTypes[i].equals(toStringMethodClass)) {
                args[i] = expected;
            } else {
                args[i] = null; // other parameters are irrelevant for this test
            }
        }

        // Instantiate the ConfigMappingInterface implementation
        Object instance = ctor.newInstance(args);

        // -------------------------------------------------------------
        // Invoke getToStringMethod() via reflection and verify the result
        // -------------------------------------------------------------
        Method getToStringMethod = ConfigMappingInterface.class.getMethod("getToStringMethod");
        Object actual = getToStringMethod.invoke(instance);

        assertSame("The returned ToStringMethod should be the one supplied to the constructor", expected, actual);
    }
}
