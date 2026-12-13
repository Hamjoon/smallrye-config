package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurableConfigSource_getValue_3_STest {

    @Test
    public void testGetValue() {
        // Create a configurable config source instance.
        ConfigurableConfigSource source = new ConfigurableConfigSource();

        // Populate it with a known property.
        source.setValue("my.property", "myValue");

        // Verify that the value can be retrieved correctly.
        assertEquals("myValue", source.getValue("my.property"));

        // Verify that a non‑existent property returns null.
        assertNull(source.getValue("unknown.property"));
    }
}
