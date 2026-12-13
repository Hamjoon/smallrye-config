package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code writeReplace()} method of {@link EnvConfigSource}.
 * The method is expected to return a new instance of the inner {@code Ser} class.
 */
public class EnvConfigSource_writeReplace_5_SBTest {

    @Test
    public void testWriteReplace() throws Exception {
        // Arrange – create an instance of the class under test.
        // EnvConfigSource has a public no‑arg constructor in the library; if it does not,
        // reflection can be used to obtain one, but for the purpose of this test we assume it exists.
        EnvConfigSource source = new EnvConfigSource();

        // Act – invoke the method under test.
        Object replacement = source.writeReplace();

        // Assert – the returned object must be a non‑null instance of the inner class EnvConfigSource.Ser.
        assertNotNull("writeReplace() must not return null", replacement);

        // The inner class may be package‑private or private, therefore we use reflection to obtain it.
        Class<?> serClass = Class.forName("io.smallrye.config.EnvConfigSource$Ser");

        // Verify the type.
        assertThat("writeReplace() must return an instance of EnvConfigSource.Ser",
                replacement, Matchers.instanceOf(serClass));

        // Additional sanity checks: the class name and its enclosing class.
        assertEquals("Returned object's simple name should be 'Ser'",
                "Ser", replacement.getClass().getSimpleName());
        assertEquals("Enclosing class of the returned object should be EnvConfigSource",
                EnvConfigSource.class, replacement.getClass().getEnclosingClass());
    }
}
