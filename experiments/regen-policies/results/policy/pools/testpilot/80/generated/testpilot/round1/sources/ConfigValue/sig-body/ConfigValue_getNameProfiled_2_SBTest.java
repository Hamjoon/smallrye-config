package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getNameProfiled_2_SBTest {

    @Test
    public void testGetNameProfiled() {
        // ConfigValue without a profile – should return the plain name
        ConfigValue withoutProfile = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withProfile(null)
                .withConfigSourceName("testSource")
                .withConfigSourceOrdinal(100)
                .build();

        assertEquals("my.prop", withoutProfile.getNameProfiled());

        // ConfigValue with a profile – should prepend "%<profile>."
        ConfigValue withProfile = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withProfile("dev")
                .withConfigSourceName("testSource")
                .withConfigSourceOrdinal(100)
                .build();

        assertEquals("%dev.my.prop", withProfile.getNameProfiled());
    }
}
