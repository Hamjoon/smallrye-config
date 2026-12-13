package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingLoader#getImplementationClass(Class)}.
 * The test verifies that a non‑mapping class causes the expected
 * {@code ConfigException} to be thrown.
 */
public class ConfigMappingLoader_getImplementationClass_5_SBTest {

    @Test
    public void testGetImplementationClass() {
        try {
            // String is not a configuration‑mapping interface, so the loader must fail.
            ConfigMappingLoader.getImplementationClass(String.class);
            fail("Expected a ConfigException because the class is not a mapping");
        } catch (Exception e) {
            // The implementation throws the exception created by ConfigMessages.msg.classIsNotAMapping(...)
            assertTrue("Exception should be ConfigException", e instanceof ConfigException);
            // The message should contain the name of the offending class.
            assertThat(e.getMessage(), Matchers.containsString(String.class.getName()));
        }
    }
}
