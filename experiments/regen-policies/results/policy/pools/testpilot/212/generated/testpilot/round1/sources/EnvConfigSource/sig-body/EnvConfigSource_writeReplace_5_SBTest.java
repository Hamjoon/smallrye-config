package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvConfigSource_writeReplace_5_SBTest {

    @Test
    public void testWriteReplace() {
        // Create an instance of the class under test.
        EnvConfigSource source = new EnvConfigSource();

        // Invoke the method under test.
        Object replacement = source.writeReplace();

        // The method must never return null.
        assertNotNull("writeReplace() returned null", replacement);

        // The returned object must be an instance of the inner class EnvConfigSource.Ser.
        Class<?> replacementClass = replacement.getClass();

        // Verify that the class is a (static) inner class of EnvConfigSource.
        assertEquals("The replacement object is not an inner class of EnvConfigSource",
                EnvConfigSource.class, replacementClass.getEnclosingClass());

        // Verify the simple name of the class is "Ser".
        assertEquals("The replacement object's class name is not 'Ser'",
                "Ser", replacementClass.getSimpleName());

        // Optionally, ensure the class implements Serializable (as expected for a writeReplace object).
        assertTrue("The replacement object should be Serializable",
                java.io.Serializable.class.isAssignableFrom(replacementClass));
    }
}
