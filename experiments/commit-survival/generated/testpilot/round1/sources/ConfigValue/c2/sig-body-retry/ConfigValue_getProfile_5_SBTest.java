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
                .withValue("123")
                .withSource("mySource")          // <-- corrected method name
                .withSourceOrdinal(100)
                .withProfile("testProfile")
                .build();

        assertEquals("testProfile", withProfile.getProfile());

        // ConfigValue without a profile (profile should be null)
        ConfigValue withoutProfile = ConfigValue.builder()
                .withName("other.prop")
                .withValue("abc")
                .withSource("otherSource")       // <-- corrected method name
                .withSourceOrdinal(200)
                .build();

        assertNull(withoutProfile.getProfile());
    }
}
