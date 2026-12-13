package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;

/**
 * Tests for {@link ConfigValue#getNameProfiled()}.
 */
public class ConfigValue_getNameProfiled_2_STest {

    @Test
    public void testGetNameProfiled() throws Exception {
        // The concrete implementation of ConfigValue is package‑private (ConfigValueImpl).
        // We instantiate it via reflection so that we can exercise the real method.
        Class<?> implClass = Class.forName("io.smallrye.config.ConfigValueImpl");
        Constructor<?> ctor = implClass.getDeclaredConstructor(
                String.class,   // name
                String.class,   // value
                String.class,   // sourceName
                int.class,      // sourceOrdinal
                String.class,   // configSourceName
                int.class,      // configSourceOrdinal
                String.class    // nameProfiled
        );
        ctor.setAccessible(true);

        // 1. A property that has been profiled (e.g. %dev.my.prop) – the profiled name should be "my.prop".
        ConfigValue profiled = (ConfigValue) ctor.newInstance(
                "%dev.my.prop",   // name (with profile prefix)
                "someValue",      // value
                "source",         // sourceName
                100,              // sourceOrdinal
                "configSource",   // configSourceName
                200,              // configSourceOrdinal
                "my.prop"         // nameProfiled (expected result)
        );
        assertEquals("my.prop", profiled.getNameProfiled());

        // 2. A property without any profile – the profiled name is identical to the original name.
        ConfigValue plain = (ConfigValue) ctor.newInstance(
                "plain.prop",     // name (no profile)
                "otherValue",     // value
                "source",         // sourceName
                100,              // sourceOrdinal
                "configSource",   // configSourceName
                200,              // configSourceOrdinal
                "plain.prop"      // nameProfiled (same as name)
        );
        assertEquals("plain.prop", plain.getNameProfiled());
    }
}
