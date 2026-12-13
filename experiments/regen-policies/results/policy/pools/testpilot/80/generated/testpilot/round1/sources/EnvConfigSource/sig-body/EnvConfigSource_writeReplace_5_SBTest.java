package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@code writeReplace()} method of {@link EnvConfigSource}.
 * The method is expected to return a new instance of the inner {@code Ser} class.
 */
public class EnvConfigSource_writeReplace_5_SBTest {

    @Test
    public void testWriteReplace() {
        // Create a real‑method mock of EnvConfigSource so that the actual
        // implementation of writeReplace() is executed.
        EnvConfigSource source = Mockito.mock(EnvConfigSource.class, Mockito.CALLS_REAL_METHODS);

        // Invoke the method under test.
        Object replacement = source.writeReplace();

        // Verify that a non‑null object is returned.
        assertNotNull("writeReplace() should not return null", replacement);

        // Verify that the returned object is an instance of the inner class EnvConfigSource.Ser.
        assertThat("writeReplace() should return an instance of EnvConfigSource.Ser",
                replacement, Matchers.instanceOf(EnvConfigSource.Ser.class));
    }
}
