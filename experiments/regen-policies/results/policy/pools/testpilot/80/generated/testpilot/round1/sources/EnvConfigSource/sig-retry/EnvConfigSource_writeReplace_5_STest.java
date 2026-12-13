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
 *
 * The original test relied on the simple class name containing
 * "SerializedForm". In recent versions of SmallRye Config the generated
 * class name may be shortened (e.g. to {@code Ser}).  The test now
 * validates the contract by checking for the presence of a {@code
 * readResolve()} method and by verifying that the deserialized object
 * matches the original source.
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

        // The replacement must not be null
        assertNotNull("writeReplace() must return a non‑null object", replacement);

        // Verify that the replacement class provides a readResolve() method
        Method readResolve;
        try {
            readResolve = replacement.getClass().getDeclaredMethod("readResolve");
        } catch (NoSuchMethodException e) {
            fail("Returned object does not provide a readResolve() method: " + replacement.getClass());
            return; // unreachable, but keeps the compiler happy
        }
        readResolve.setAccessible(true);

        // The readResolve() method should recreate an EnvConfigSource
        Object resolved = readResolve.invoke(replacement);
        assertTrue("readResolve() must return an EnvConfigSource", resolved instanceof EnvConfigSource);
        EnvConfigSource restored = (EnvConfigSource) resolved;

        // Verify that the essential properties are preserved
        assertEquals("ConfigSource name must be preserved", source.getName(), restored.getName());
        assertEquals("ConfigSource ordinal must be preserved", source.getOrdinal(), restored.getOrdinal());
    }
}
