package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getProfile_5_SBTest {

    @Test
    public void testGetProfile() {
        // Build a ConfigValue with a known profile and verify that getProfile() returns it.
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withProfile("test-profile")
                .build();

        assertEquals("test-profile", configValue.getProfile());
    }
}
