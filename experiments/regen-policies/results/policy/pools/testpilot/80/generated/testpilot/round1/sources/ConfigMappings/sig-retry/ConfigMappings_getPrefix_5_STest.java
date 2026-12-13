package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Tests for {@link ConfigMappings#getPrefix(Class)}.
 */
public class ConfigMappings_getPrefix_5_STest {

    /**
     * Verifies that {@code ConfigMappings.getPrefix} returns the prefix defined by the
     * {@code @ConfigMapping} annotation when it is present and {@code null} otherwise.
     */
    @Test
    public void testGetPrefix() {
        // Class supplied by the library that is already annotated with a prefix.
        String expected = "my.prefix";
        String actual = ConfigMappings.getPrefix(ConfigMappings.ConfigClassWithPrefix.class);
        assertEquals(expected, actual);

        // A user‑defined class without any @ConfigMapping annotation should yield null.
        String noPrefix = ConfigMappings.getPrefix(NoPrefix.class);
        assertNull(noPrefix);
    }

    // ----------------------------------------------------------------------
    // Helper types used only by this test
    // ----------------------------------------------------------------------
    /**
     * Simple class that does **not** carry a {@code @ConfigMapping} annotation.
     */
    public static class NoPrefix {
        // No members required for this test.
    }
}
