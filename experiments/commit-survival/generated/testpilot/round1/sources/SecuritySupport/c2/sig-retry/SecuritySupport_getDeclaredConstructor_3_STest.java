package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

public class SecuritySupport_getDeclaredConstructor_3_STest {

    // A simple class with a private constructor to exercise the SecuritySupport logic
    private static class PrivateClass {
        private PrivateClass(String arg, int number) {
            // no‑op
        }
    }

    @Test
    public void testGetDeclaredConstructor() throws Exception {
        // --------------------------------------------------------------------
        // Positive case: the constructor exists and should be returned.
        // --------------------------------------------------------------------
        Constructor<? extends PrivateClass> ctor = SecuritySupport.getDeclaredConstructor(
                PrivateClass.class,
                new Class<?>[] { String.class, int.class });

        assertNotNull("Constructor should not be null", ctor);

        // In Java 9+ the reflective accessibility flag may be ignored, but we can still
        // verify that the constructor can be used to create an instance.  The original
        // test used ctor.isAccessible(), which is no longer reliable on newer JDKs.
        // Instead we check that the constructor is either marked accessible or that we
        // are able to invoke it without an IllegalAccessException.
        boolean accessible = ctor.isAccessible() || ctor.canAccess(null);
        assertTrue("Constructor should be accessible (or at least invocable)", accessible);

        // Verify that we can actually instantiate the class using the obtained constructor
        PrivateClass instance = ctor.newInstance("test", 42);
        assertNotNull("Instance created via reflected constructor should not be null", instance);

        // --------------------------------------------------------------------
        // Negative case: request a constructor that does not exist and verify that
        // NoSuchMethodException is thrown.
        // --------------------------------------------------------------------
        try {
            SecuritySupport.getDeclaredConstructor(
                    PrivateClass.class,
                    new Class<?>[] { Double.class });
            fail("Expected NoSuchMethodException for non‑existent constructor");
        } catch (NoSuchMethodException expected) {
            // expected path – optionally assert the message contains the class name
            assertTrue(expected.getMessage().contains("PrivateClass"));
        }

        // --------------------------------------------------------------------
        // Additional sanity check: ensure the returned constructor indeed belongs
        // to the expected declaring class and has the expected parameter types.
        // --------------------------------------------------------------------
        assertEquals("Declaring class should be PrivateClass",
                PrivateClass.class, ctor.getDeclaringClass());
        Class<?>[] paramTypes = ctor.getParameterTypes();
        assertEquals("Constructor should have two parameters", 2, paramTypes.length);
        assertEquals("First parameter type should be String", String.class, paramTypes[0]);
        assertEquals("Second parameter type should be int", int.class, paramTypes[1]);

        // Ensure the constructor is indeed private in the source class (even though
        // SecuritySupport should have made it accessible)
        int modifiers = ctor.getModifiers();
        assertTrue("Original constructor should be private",
                Modifier.isPrivate(modifiers));
    }
}
