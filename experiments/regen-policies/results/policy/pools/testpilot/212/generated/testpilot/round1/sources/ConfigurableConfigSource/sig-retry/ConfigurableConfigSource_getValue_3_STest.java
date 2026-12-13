package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurableConfigSource_getValue_3_STest {

    @Test
    public void testGetValue() {
        // ConfigurableConfigSource requires a ConfigSourceFactory; a simple no‑op
        // implementation is sufficient for this test because we only use the
        // mutable behaviour provided by ConfigurableConfigSource itself.
        ConfigSourceFactory dummyFactory = properties -> null;

        // Create a configurable config source instance.
        ConfigurableConfigSource source = new ConfigurableConfigSource(dummyFactory);

        // Populate it with a known property.
        source.setValue("my.property", "myValue");

        // Verify that the value can be retrieved correctly.
        assertEquals("myValue", source.getValue("my.property"));

        // Verify that a non‑existent property returns null.
        assertNull(source.getValue("unknown.property"));
    }
}
