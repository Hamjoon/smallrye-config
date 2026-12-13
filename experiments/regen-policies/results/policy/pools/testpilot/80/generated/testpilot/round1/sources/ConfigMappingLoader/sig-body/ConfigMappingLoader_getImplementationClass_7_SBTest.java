package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingLoader#getImplementationClass(Class)}.
 * The test verifies that a class which is not a configuration‑mapping interface
 * causes the expected exception to be thrown.
 */
public class ConfigMappingLoader_getImplementationClass_7_SBTest {

    @Test
    public void testGetImplementationClass() {
        // A simple class that is *not* a config‑mapping interface.
        class NotMapping {
        }

        try {
            ConfigMappingLoader.getImplementationClass(NotMapping.class);
            fail("Expected an exception because the class is not a config mapping");
        } catch (RuntimeException e) {
            // The implementation should throw the exception created by ConfigMessages.msg.classIsNotAMapping(...)
            // Verify that the exception message mentions the class name we passed.
            assertThat(e.getMessage(), Matchers.containsString(NotMapping.class.getName()));
        }
    }
}
