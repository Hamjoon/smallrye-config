package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingLoader#getConfigMapping(Class)}.
 * <p>
 * The method is expected to reject classes that are not valid config‑mapping
 * interfaces (e.g. concrete classes, non‑annotated interfaces) by throwing an
 * {@link IllegalArgumentException} with a message produced by
 * {@link ConfigMessages#msg}.
 */
public class ConfigMappingLoader_getConfigMapping_2_STest {

    /**
     * Verifies that {@code ConfigMappingLoader.getConfigMapping} throws an
     * {@link IllegalArgumentException} when the supplied type is not a valid
     * config‑mapping interface.
     */
    @Test
    public void testGetConfigMapping() {
        // A concrete class – definitely not a config‑mapping interface.
        class NotAnInterface {}

        try {
            ConfigMappingLoader.getConfigMapping(NotAnInterface.class);
            fail("Expected IllegalArgumentException to be thrown for an invalid config mapping class");
        } catch (IllegalArgumentException e) {
            // The expected message is produced by ConfigMessages.msg.invalidConfigMappingClass(...)
            String expectedMessage = ConfigMessages.msg.invalidConfigMappingClass(NotAnInterface.class).getMessage();
            assertThat("Exception message should match the one from ConfigMessages",
                    e.getMessage(), Matchers.equalTo(expectedMessage));
        }
    }
}
