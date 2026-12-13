package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

public class SmallRyeConfig_getValue_18_STest {

    @Test
    public void testGetValue() {
        // set up system properties that will be picked up by the default config sources
        System.setProperty("my.int", "42");
        System.setProperty("my.bool", "true");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .build();

        // successful conversion to Integer
        Integer intVal = config.getValue("my.int", Converters.INTEGER);
        assertEquals(Integer.valueOf(42), intVal);

        // successful conversion to Boolean
        Boolean boolVal = config.getValue("my.bool", Converters.BOOLEAN);
        assertEquals(Boolean.TRUE, boolVal);

        // missing key should result in NoSuchElementException
        try {
            config.getValue("missing.key", Converters.STRING);
            fail("Expected NoSuchElementException for missing configuration key");
        } catch (NoSuchElementException expected) {
            // expected exception
        } finally {
            // clean up the system properties to avoid side‑effects on other tests
            System.clearProperty("my.int");
            System.clearProperty("my.bool");
        }
    }
}
