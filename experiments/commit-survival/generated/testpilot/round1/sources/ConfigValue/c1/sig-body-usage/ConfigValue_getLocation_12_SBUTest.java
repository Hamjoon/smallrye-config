package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getLocation_12_SBUTest {

    @Test
    public void testGetLocation() {
        // Scenario 1 – line number is present (>=0)
        ConfigValue withLine = new ConfigValue("my.prop", "myValue", "mySource", 42);
        assertEquals("mySource:42", withLine.getLocation());

        // Scenario 2 – line number is absent (set to -1)
        ConfigValue withoutLine = new ConfigValue("my.prop", "myValue", "mySource", -1);
        assertEquals("mySource", withoutLine.getLocation());
    }
}
