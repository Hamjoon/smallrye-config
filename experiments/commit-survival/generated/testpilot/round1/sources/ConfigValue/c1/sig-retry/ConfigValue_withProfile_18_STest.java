package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_withProfile_18_STest {

    @Test
    public void testWithProfile() {
        // Build an original ConfigValue without a profile
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                // The builder does not expose a withSourceName method in this version,
                // so we omit setting the source name (it will be null).
                .withSourceOrdinal(100)
                .build();

        // Verify the original has no profile
        assertNull("Original profile should be null", original.getProfile());

        // Create a new ConfigValue with a profile
        ConfigValue withProfile = original.withProfile("dev");

        // The new instance must be different (immutability)
        assertNotSame("withProfile should return a new instance", original, withProfile);

        // The profile must be set correctly
        assertEquals("Profile should be set to 'dev'", "dev", withProfile.getProfile());

        // All other attributes must be unchanged
        assertEquals(original.getName(), withProfile.getName());
        assertEquals(original.getValue(), withProfile.getValue());
        assertEquals(original.getSourceName(), withProfile.getSourceName());
        assertEquals(original.getSourceOrdinal(), withProfile.getSourceOrdinal());

        // Calling withProfile(null) should produce a ConfigValue with a null profile
        ConfigValue clearedProfile = withProfile.withProfile(null);
        assertNull("Profile should be cleared to null", clearedProfile.getProfile());
        // Other fields must still be identical
        assertEquals(withProfile.getName(), clearedProfile.getName());
        assertEquals(withProfile.getValue(), clearedProfile.getValue());
        assertEquals(withProfile.getSourceName(), clearedProfile.getSourceName());
        assertEquals(withProfile.getSourceOrdinal(), clearedProfile.getSourceOrdinal());
    }
}
