package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withProfile_18_SBTest {

    @Test
    public void testWithProfile() {
        // Create an original ConfigValue with a known profile
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withProfile("default")
                .build();

        // Apply a new profile
        ConfigValue withNewProfile = original.withProfile("test");

        // The returned instance must be a different object
        assertNotSame("withProfile should return a new ConfigValue instance", original, withNewProfile);

        // All other attributes must stay the same
        assertEquals("Name must be preserved", original.getName(), withNewProfile.getName());
        assertEquals("Value must be preserved", original.getValue(), withNewProfile.getValue());
        assertEquals("Config source name must be preserved",
                original.getConfigSourceName(), withNewProfile.getConfigSourceName());
        assertEquals("Config source ordinal must be preserved",
                original.getConfigSourceOrdinal(), withNewProfile.getConfigSourceOrdinal());

        // The profile must be the one supplied to withProfile
        assertEquals("Profile must be updated to the supplied value", "test", withNewProfile.getProfile());

        // Original profile must remain unchanged
        assertEquals("Original profile must stay unchanged", "default", original.getProfile());
    }
}
