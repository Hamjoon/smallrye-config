package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingLoader_getConfigMapping_2_SBUTest {

    @Test
    public void testGetConfigMapping_invalidClass_throwsException() {
        // A class that is NOT annotated with @ConfigMapping and therefore is invalid for ConfigMappingLoader
        class NotAConfigMapping {}

        try {
            ConfigMappingLoader.getConfigMapping(NotAConfigMapping.class);
            fail("Expected IllegalArgumentException to be thrown for an invalid config‑mapping class");
        } catch (IllegalArgumentException e) {
            // The message should be the one produced by ConfigMessages for an invalid mapping class.
            // The ConfigMessages method expects a Class that extends ConfigMapping, so we cast to raw Class.
            @SuppressWarnings("unchecked")
            String expectedMessage = ConfigMessages.msg
                    .invalidConfigMappingClass((Class) NotAConfigMapping.class)
                    .getMessage();

            assertEquals("Exception message does not match the expected ConfigMessages output",
                         expectedMessage, e.getMessage());
        }
    }
}
