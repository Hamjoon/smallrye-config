package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class SecuritySupport_getDeclaredConstructor_3_STest {

    // Sample class with a private constructor to exercise reflection access
    private static class Sample {
        private final String text;
        private final int number;

        private Sample(String text, int number) {
            this.text = text;
            this.number = number;
        }

        // simple getters for verification
        String getText() {
            return text;
        }

        int getNumber() {
            return number;
        }
    }

    @Test
    public void testGetDeclaredConstructor() throws Exception {
        // --------------------------------------------------------------------
        // Positive path: retrieve the private constructor (String, int) and
        // instantiate the object via the returned Constructor.
        // --------------------------------------------------------------------
        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(
                Sample.class, String.class, int.class);

        assertNotNull("Constructor should not be null", ctor);

        // Ensure the constructor is made accessible – SecuritySupport may not
        // automatically set the flag, so we do it explicitly.
        SecuritySupport.setAccessible(ctor);
        assertTrue("Constructor should be accessible", ctor.isAccessible());

        // Create an instance using the constructor
        Sample instance = ctor.newInstance("hello", 42);
        assertNotNull("Instance created via constructor should not be null", instance);
        assertEquals("hello", instance.getText());
        assertEquals(42, instance.getNumber());

        // --------------------------------------------------------------------
        // Negative path: request a constructor that does not exist and verify
        // that NoSuchMethodException is thrown.
        // --------------------------------------------------------------------
        try {
            SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
            fail("Expected NoSuchMethodException for missing constructor signature");
        } catch (NoSuchMethodException expected) {
            // expected exception – test passes
        }
    }
}
