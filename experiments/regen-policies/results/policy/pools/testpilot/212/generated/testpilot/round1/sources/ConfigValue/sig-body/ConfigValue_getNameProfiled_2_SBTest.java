package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getNameProfiled_2_SBTest {

    @Test
    public void testGetNameProfiled() {
        // Case 1: no profile (profile == null) → name is returned unchanged
        ConfigValue noProfile = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withProfile(null)
                .build();
        assertEquals("my.prop", noProfile.getNameProfiled());

        // Case 2: profile is set → name is prefixed with "%<profile>."
        ConfigValue withProfile = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withProfile("dev")
                .build();
        assertEquals("%dev.my.prop", withProfile.getNameProfiled());
    }
}
