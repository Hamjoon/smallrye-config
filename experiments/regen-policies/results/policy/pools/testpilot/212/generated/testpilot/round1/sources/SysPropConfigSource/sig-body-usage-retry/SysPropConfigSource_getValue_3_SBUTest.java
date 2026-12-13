package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class SysPropConfigSource_getValue_3_SBUTest {

    @Test
    public void testGetValue() {
        // Arrange – set system properties that the SysPropConfigSource will read
        System.setProperty("simple.key", "simpleValue");
        System.setProperty("%profiled.key", "profiledValue");

        // Act – create the config source and query values
        SysPropConfigSource source = new SysPropConfigSource();

        // Assert – normal (non‑profiled) property is returned correctly
        assertEquals("simpleValue", source.getValue("simple.key"));

        // Assert – profiled property is returned as stored (since no profile handling is applied)
        assertEquals("profiledValue", source.getValue("%profiled.key"));

        // Clean‑up – remove the test properties to avoid side‑effects on other tests
        System.clearProperty("simple.key");
        System.clearProperty("%profiled.key");
    }
}
