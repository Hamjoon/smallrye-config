package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests the {@link EnvConfigSource#getPropertyNames()} method.
 */
public class EnvConfigSource_getPropertyNames_2_SBTest {

    @Test
    public void testGetPropertyNames() {
        // Create the config source (uses the current process environment)
        EnvConfigSource source = new EnvConfigSource();

        // The expected set of property names is the set of environment variable names
        Set<String> expected = System.getenv().keySet();

        // The actual set returned by the source
        Set<String> actual = source.getPropertyNames();

        // Verify that the actual set contains all the expected environment variable names.
        // EnvConfigSource may also expose additional normalized names, so we only
        // assert that every original environment variable name is present.
        assertTrue("The actual property names should contain all environment variable names",
                actual.containsAll(expected));
    }
}
