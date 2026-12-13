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
                .withValue("123")
                .sourceName("mySource")          // <-- corrected method name
                .sourceOrdinal(100)              // <-- corrected method name
                .withProfile("dev")
                .build();

        assertEquals("dev", withProfile.getProfile());

        // ConfigValue without a profile (should return null)
        ConfigValue withoutProfile = ConfigValue.builder()
                .withName("my.other.prop")
                .withValue("456")
                .sourceName("otherSource")       // <-- corrected method name
                .sourceOrdinal(200)              // <-- corrected method name
                .build();

        assertNull(withoutProfile.getProfile());
    }
}
