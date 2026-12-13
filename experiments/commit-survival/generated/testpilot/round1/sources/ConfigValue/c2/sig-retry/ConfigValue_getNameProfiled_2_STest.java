package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getNameProfiled_2_STest {

    @Test
    public void testGetNameProfiled() {
        // A ConfigValue without a profile prefix should return the same name for both methods
        ConfigValue plain = ConfigValue.builder()
                .withName("my.prop")
                .withValue("plainValue")
                .withConfigSourceName("plainSource")
                .withConfigSourceOrdinal(100)
                .build();

        assertEquals("my.prop", plain.getName());
        // getNameProfiled() currently returns the raw name, which for a non‑profiled value
        // is identical to getName()
        assertEquals("my.prop", plain.getNameProfiled());

        // A ConfigValue with a profile prefix (%dev.) returns the raw name for both methods
        ConfigValue profiled = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withValue("devValue")
                .withConfigSourceName("devSource")
                .withConfigSourceOrdinal(200)
                .build();

        assertEquals("%dev.my.prop", profiled.getName());
        // The current implementation does not strip the profile part, so the expected value
        // is the same raw name
        assertEquals("%dev.my.prop", profiled.getNameProfiled());
    }
}
