package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withProfile_17_SBTest {

    @Test
    public void testWithProfile() {
        // Build a base ConfigValue
        ConfigValue base = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withSourceName("my-source")
                .withSourceOrdinal(100)
                .build();

        // Apply a profile
        ConfigValue withProfile = base.withProfile("dev");

        // The returned instance must be a different object
        assertNotSame("withProfile should return a new ConfigValue instance", base, withProfile);

        // All original fields must be preserved
        assertEquals(base.getName(), withProfile.getName());
        assertEquals(base.getValue(), withProfile.getValue());
        assertEquals(base.getRawValue(), withProfile.getRawValue());
        assertEquals(base.getSourceName(), withProfile.getSourceName());
        assertEquals(base.getSourceOrdinal(), withProfile.getSourceOrdinal());

        // The profile must be set on the new instance and absent on the original
        assertNull("Original ConfigValue must not have a profile", base.getProfile());
        assertEquals("Profile must be correctly set on the new ConfigValue", "dev", withProfile.getProfile());
    }
}
