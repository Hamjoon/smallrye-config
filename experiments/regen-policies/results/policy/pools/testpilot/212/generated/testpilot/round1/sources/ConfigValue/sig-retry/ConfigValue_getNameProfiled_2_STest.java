package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigValue#getNameProfiled()}.
 */
public class ConfigValue_getNameProfiled_2_STest {

    @Test
    public void testGetNameProfiled() {
        // 1. A property that has been profiled (e.g. %dev.my.prop) – the profiled name should be "my.prop".
        ConfigValue profiled = ConfigValue.builder()
                .name("%dev.my.prop")          // name (with profile prefix)
                .value("someValue")            // value
                .sourceName("source")          // sourceName
                .sourceOrdinal(100)            // sourceOrdinal
                .configSourceName("configSource") // configSourceName
                .configSourceOrdinal(200)      // configSourceOrdinal
                .nameProfiled("my.prop")       // nameProfiled (expected result)
                .build();

        assertEquals("my.prop", profiled.getNameProfiled());

        // 2. A property without any profile – the profiled name is identical to the original name.
        ConfigValue plain = ConfigValue.builder()
                .name("plain.prop")            // name (no profile)
                .value("otherValue")           // value
                .sourceName("source")          // sourceName
                .sourceOrdinal(100)            // sourceOrdinal
                .configSourceName("configSource") // configSourceName
                .configSourceOrdinal(200)      // configSourceOrdinal
                .nameProfiled("plain.prop")    // nameProfiled (same as name)
                .build();

        assertEquals("plain.prop", plain.getNameProfiled());
    }
}
