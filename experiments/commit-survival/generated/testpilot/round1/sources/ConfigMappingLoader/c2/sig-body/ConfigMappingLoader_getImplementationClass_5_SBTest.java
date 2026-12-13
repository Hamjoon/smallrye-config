package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingLoader#getImplementationClass(Class)}.
 *
 * The test verifies that the method throws the expected exception when the supplied
 * type is not a configuration‑mapping interface. In that situation the internal
 * {@code ConfigMappingInterface#getConfigurationInterface} call returns {@code null}
 * and the method should raise the exception created by {@code ConfigMessages.msg.classIsNotAMapping}.
 */
public class ConfigMappingLoader_getImplementationClass_5_SBTest {

    @Test
    public void testGetImplementationClassThrowsForNonMapping() {
        try {
            // String is definitely not a configuration‑mapping interface.
            ConfigMappingLoader.getImplementationClass(String.class);
            fail("Expected an exception because the supplied class is not a config mapping");
        } catch (RuntimeException e) {
            // The exact exception type is implementation‑specific, but the message must contain the class name.
            assertThat(e.getMessage(), Matchers.containsString(String.class.getName()));
        }
    }
}
