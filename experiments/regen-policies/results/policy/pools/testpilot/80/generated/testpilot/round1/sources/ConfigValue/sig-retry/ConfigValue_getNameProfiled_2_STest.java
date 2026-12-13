package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getNameProfiled_2_STest {

    @Test
    public void testGetNameProfiled() {
        // ConfigValue with a profile – the name should be prefixed with the profile
        ConfigValue withProfile = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withProfile("dev")
                .build();

        // SmallRye Config prefixes the profile with a '%' character
        assertEquals("%dev.my.prop", withProfile.getNameProfiled());

        // ConfigValue without a profile – the name should be returned unchanged
        ConfigValue withoutProfile = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .build();

        assertEquals("my.prop", withoutProfile.getNameProfiled());
    }
}
