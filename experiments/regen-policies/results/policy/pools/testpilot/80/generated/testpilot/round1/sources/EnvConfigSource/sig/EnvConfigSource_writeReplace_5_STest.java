package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Tests the {@code writeReplace()} method of {@link EnvConfigSource}.
 * The method is private (as required for Java serialization) and should
 * return a {@code SerializedForm} instance that can be deserialized back
 * to an equivalent {@code EnvConfigSource}.
 */
public class EnvConfigSource_writeReplace_5_STest {

    @Test
    public void testWriteReplace() throws Exception {
        // Create a source instance (uses the default constructor)
        EnvConfigSource source = new EnvConfigSource();

        // Access the private writeReplace() method via reflection
        Method writeReplace = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object replacement = writeReplace.invoke(source);

        // The replacement must not be null and its class name should contain "SerializedForm"
        assertNotNull("writeReplace() must return a non‑null object", replacement);
        String simpleName = replacement.getClass().getSimpleName();
        assertTrue("Returned object should be a SerializedForm, but was: " + simpleName,
                simpleName.contains("SerializedForm"));

        // The SerializedForm should be able to recreate an equivalent EnvConfigSource
        Method readResolve = replacement.getClass().getDeclaredMethod("readResolve");
        readResolve.setAccessible(true);
        Object resolved = readResolve.invoke(replacement);

        assertTrue("readResolve() must return an EnvConfigSource", resolved instanceof EnvConfigSource);
        EnvConfigSource restored = (EnvConfigSource) resolved;

        // Verify that the essential properties are preserved
        assertEquals("ConfigSource name must be preserved", source.getName(), restored.getName());
        assertEquals("ConfigSource ordinal must be preserved", source.getOrdinal(), restored.getOrdinal());
    }
}
