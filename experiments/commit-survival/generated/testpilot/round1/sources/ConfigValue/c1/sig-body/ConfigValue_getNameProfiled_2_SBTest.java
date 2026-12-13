package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getNameProfiled_2_SBTest {

    @Test
    public void testGetNameProfiled() {
        // Case 1: profile is null – the name should be returned unchanged
        ConfigValue withoutProfile = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withProfile(null)
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .build();

        assertEquals("my.prop", withoutProfile.getNameProfiled());

        // Case 2: profile is set – the name should be prefixed with "%<profile>."
        ConfigValue withProfile = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withProfile("dev")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .build();

        assertEquals("%dev.my.prop", withProfile.getNameProfiled());
    }
}
