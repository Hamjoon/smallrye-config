package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withProfile_18_STest {

    @Test
    public void testWithProfile() {
        // Create a ConfigValue without a profile using the builder API
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withSourceOrdinal(100)
                .withSourceName("mySource")
                .build();

        // Verify initial state
        assertEquals("my.prop", original.getName());
        assertEquals("123", original.getValue());
        assertEquals(100, original.getSourceOrdinal());
        assertEquals("mySource", original.getSourceName());
        assertNull("Profile should be null initially", original.getProfile());

        // Apply a profile
        ConfigValue withProfile = original.withProfile("dev");

        // The returned instance must contain the new profile
        assertEquals("dev", withProfile.getProfile());

        // All other attributes must be unchanged
        assertEquals(original.getName(), withProfile.getName());
        assertEquals(original.getValue(), withProfile.getValue());
        assertEquals(original.getSourceOrdinal(), withProfile.getSourceOrdinal());
        assertEquals(original.getSourceName(), withProfile.getSourceName());

        // The original instance must remain unchanged (profile still null)
        assertNull("Original instance must stay unchanged", original.getProfile());
    }
}
