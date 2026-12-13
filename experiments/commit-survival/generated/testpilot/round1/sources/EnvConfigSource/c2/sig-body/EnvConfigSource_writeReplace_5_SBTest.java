package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code writeReplace()} method of {@link EnvConfigSource}.
 * The method is expected to return a new instance of the private static
 * inner class {@code EnvConfigSource.Ser}.
 */
public class EnvConfigSource_writeReplace_5_SBTest {

    @Test
    public void testWriteReplace() {
        // Arrange: create a fresh EnvConfigSource instance.
        EnvConfigSource source = new EnvConfigSource();

        // Act: invoke the method under test.
        Object replacement = source.writeReplace();

        // Assert: the returned object must be non‑null.
        assertNotNull("writeReplace() must not return null", replacement);

        // Assert: the returned object must be an instance of the inner class EnvConfigSource.Ser.
        // The inner class is package‑private, so we refer to it via the outer class name.
        Class<?> serClass;
        try {
            serClass = Class.forName("io.smallrye.config.EnvConfigSource$Ser");
        } catch (ClassNotFoundException e) {
            fail("Inner class EnvConfigSource$Ser could not be found: " + e);
            return; // unreachable, but keeps the compiler happy
        }

        assertThat("writeReplace() must return an instance of EnvConfigSource.Ser",
                replacement, Matchers.instanceOf(serClass));

        // Additionally, ensure that the returned object is a *new* instance, not the source itself.
        assertNotSame("writeReplace() should not return the original source object",
                source, replacement);
    }
}
