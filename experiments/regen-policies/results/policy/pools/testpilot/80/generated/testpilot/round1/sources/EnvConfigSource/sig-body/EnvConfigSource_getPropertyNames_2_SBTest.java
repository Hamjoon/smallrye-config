package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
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

        // Verify that both sets are equal
        assertThat(actual, Matchers.equalTo(expected));
    }
}
