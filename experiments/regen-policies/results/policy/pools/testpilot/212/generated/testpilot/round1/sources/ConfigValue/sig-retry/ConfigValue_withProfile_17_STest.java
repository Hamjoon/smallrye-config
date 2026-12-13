package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withProfile_17_STest {

    @Test
    public void testWithProfile() {
        // Arrange: create a ConfigValue without a profile using the builder
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")          // name
                .withValue("123")             // value
                .withRawValue("123")          // rawValue
                .withSourceName("mySource")   // sourceName
                .withSourceOrdinal(100)       // sourceOrdinal
                .build();                     // profile defaults to null

        // Act: create a new ConfigValue with a specific profile
        ConfigValue withDevProfile = original.withProfile("dev");

        // Assert: the new instance has the requested profile
        assertEquals("dev", withDevProfile.getProfile());

        // Assert: all other properties are unchanged
        assertEquals(original.getName(), withDevProfile.getName());
        assertEquals(original.getValue(), withDevProfile.getValue());
        assertEquals(original.getRawValue(), withDevProfile.getRawValue());
        assertEquals(original.getSourceName(), withDevProfile.getSourceName());
        assertEquals(original.getSourceOrdinal(), withDevProfile.getSourceOrdinal());

        // Assert: the original instance remains unchanged (profile still null)
        assertNull(original.getProfile());
    }
}
