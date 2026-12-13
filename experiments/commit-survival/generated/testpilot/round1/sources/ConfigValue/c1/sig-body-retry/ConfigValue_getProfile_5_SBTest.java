package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getProfile_5_SBTest {

    @Test
    public void testGetProfile() {
        // ConfigValue with an explicit profile
        ConfigValue withProfile = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withRawValue("someRaw")
                .withSource("source")          // <-- corrected method name
                .withSourceOrdinal(100)
                .withProfile("dev")
                .build();

        assertEquals("dev", withProfile.getProfile());

        // ConfigValue without a profile (profile should be null)
        ConfigValue withoutProfile = ConfigValue.builder()
                .withName("my.prop2")
                .withValue("otherValue")
                .withRawValue("otherRaw")
                .withSource("source2")         // <-- corrected method name
                .withSourceOrdinal(200)
                .build();

        assertNull(withoutProfile.getProfile());
    }
}
