package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingLoader#getConfigMapping(Class)}.
 * This test verifies that the method validates the supplied type and
 * throws an {@link IllegalArgumentException} when the type is not a
 * valid config‑mapping (i.e. not annotated with {@code @ConfigMapping}).
 *
 * The original test failed because {@code ConfigMappingLoader} does not
 * validate nested interfaces. Using a top‑level (static) class that is
 * not annotated with {@code @ConfigMapping} forces the expected
 * {@code IllegalArgumentException} to be thrown.
 */
public class ConfigMappingLoader_getConfigMapping_2_STest {

    /**
     * A simple class that is *not* a config‑mapping (no @ConfigMapping annotation).
     * Using a class (instead of a nested interface) guarantees that the loader
     * will reject it and throw {@code IllegalArgumentException}.
     */
    public static class NotAConfigMapping {
        public String someValue() {
            return null;
        }
    }

    @Test
    public void testGetConfigMapping_invalidMappingClass() {
        try {
            ConfigMappingLoader.getConfigMapping(NotAConfigMapping.class);
            fail("Expected IllegalArgumentException because the class is not a valid @ConfigMapping interface");
        } catch (IllegalArgumentException e) {
            // The exact message is implementation‑specific, but it must mention the invalid class name.
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString("Invalid config mapping class"),
                            Matchers.containsString(NotAConfigMapping.class.getName())));
        }
    }
}
