package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getProfile_5_STest {

    @Test
    public void testGetProfile() {
        // ConfigValue with an explicit profile
        ConfigValue withProfile = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("value")
                .withSourceName("source")
                .withSourceOrdinal(100)
                .withProfile("dev")
                .build();

        assertEquals("dev", withProfile.getProfile());

        // ConfigValue without a profile (should return null)
        ConfigValue withoutProfile = ConfigValue.builder()
                .withName("my.other.prop")
                .withValue("otherValue")
                .withRawValue("otherValue")
                .withSourceName("otherSource")
                .withSourceOrdinal(200)
                .build();

        assertNull(withoutProfile.getProfile());
    }
}
