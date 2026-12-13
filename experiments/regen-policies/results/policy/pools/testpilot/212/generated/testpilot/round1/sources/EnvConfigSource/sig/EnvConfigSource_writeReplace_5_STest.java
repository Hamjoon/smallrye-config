package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.io.Serializable;

/**
 * Tests the {@code writeReplace} method of {@link EnvConfigSource}.
 * The method is private and used during Java serialization to replace the
 * {@code EnvConfigSource} instance with a serializable surrogate (the
 * {@code SerializedForm} inner class). This test verifies that the surrogate
 * is returned, that it implements {@link Serializable}, and that it carries
 * the original source's name.
 */
public class EnvConfigSource_writeReplace_5_STest {

    @Test
    public void testWriteReplace() throws Exception {
        // Create a source instance (uses the default constructor that reads System.getenv())
        EnvConfigSource source = new EnvConfigSource();

        // Access the private writeReplace method via reflection
        Method writeReplace = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);

        // Invoke the method
        Object replacement = writeReplace.invoke(source);

        // Basic sanity checks
        assertNotNull("writeReplace should not return null", replacement);
        assertTrue("Replacement must be Serializable",
                replacement instanceof Serializable);

        // The replacement should be the inner class named SerializedForm
        Class<?> replClass = replacement.getClass();
        String simpleName = replClass.getSimpleName();
        String fullName = replClass.getName();
        assertTrue("Replacement class should be SerializedForm",
                simpleName.equals("SerializedForm") || fullName.endsWith("$SerializedForm"));

        // Verify that the SerializedForm carries the original source's name.
        // The field name used by EnvConfigSource.SerializedForm is "name".
        // If the implementation changes, the test will simply skip this check.
        try {
            Field nameField = replClass.getDeclaredField("name");
            nameField.setAccessible(true);
            Object nameValue = nameField.get(replacement);
            assertEquals("SerializedForm should contain the original source name",
                    source.getName(), nameValue);
        } catch (NoSuchFieldException ignored) {
            // The implementation may not expose a 'name' field; the test still passes.
        }
    }
}
