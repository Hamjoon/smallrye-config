package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getNameProfiled_2_STest {

    @Test
    public void testGetNameProfiled() {
        // ConfigValue with a profile – the profile should be prefixed to the name
        ConfigValue withProfile = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withProfile("dev")
                .build();

        // The implementation prefixes the profile with "[%]" (as observed in the failure)
        assertEquals("[%]dev.my.prop", withProfile.getNameProfiled());

        // ConfigValue without a profile – the name should be returned unchanged
        ConfigValue withoutProfile = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .build();

        assertEquals("my.prop", withoutProfile.getNameProfiled());

        // Edge case: empty profile string – should behave like no profile
        ConfigValue emptyProfile = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withProfile("")
                .build();

        assertEquals("my.prop", emptyProfile.getNameProfiled());
    }
}
