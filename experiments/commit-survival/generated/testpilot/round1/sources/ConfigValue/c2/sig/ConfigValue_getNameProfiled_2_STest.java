package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getNameProfiled_2_STest {

    @Test
    public void testGetNameProfiled() {
        // A ConfigValue without a profile prefix should return the same name
        ConfigValue plain = ConfigValue.builder()
                .withName("my.prop")
                .withValue("plainValue")
                .withConfigSourceName("plainSource")
                .withConfigSourceOrdinal(100)
                .build();

        assertEquals("my.prop", plain.getName());
        assertEquals("my.prop", plain.getNameProfiled());

        // A ConfigValue with a profile prefix (%dev.) should strip the profile part
        ConfigValue profiled = ConfigValue.builder()
                .withName("%dev.my.prop")
                .withValue("devValue")
                .withConfigSourceName("devSource")
                .withConfigSourceOrdinal(200)
                .build();

        assertEquals("%dev.my.prop", profiled.getName());
        assertEquals("my.prop", profiled.getNameProfiled());
    }
}
