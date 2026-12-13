package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingLoader#configMappingObject(Class, ConfigMappingContext)}.
 */
public class ConfigMappingLoader_configMappingObject_6_STest {

    // A simple interface that is NOT annotated with @ConfigMapping.
    // The loader should reject this and throw an IllegalArgumentException.
    static interface NotAnnotated {
        String foo();
    }

    @Test
    public void testConfigMappingObject() {
        // Mock a ConfigMappingContext – it will never be consulted because the interface is invalid.
        ConfigMappingContext ctx = Mockito.mock(ConfigMappingContext.class);

        try {
            ConfigMappingLoader.configMappingObject(NotAnnotated.class, ctx);
            fail("Expected IllegalArgumentException because the interface is not annotated with @ConfigMapping");
        } catch (IllegalArgumentException e) {
            // The message should be the one produced by ConfigMessages.msg.mappingNotAnnotated(...)
            String expectedMessage = ConfigMessages.msg.mappingNotAnnotated(NotAnnotated.class);
            assertThat(e.getMessage(), Matchers.equalTo(expectedMessage));
        }
    }
}
