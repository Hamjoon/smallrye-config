package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getValue_3_SBUTest {

    @Test
    public void testGetValue() {
        // Normal value
        ConfigValue cv = new ConfigValue("my.prop", "myValue", "mySource", 100);
        assertEquals("myValue", cv.getValue());

        // Null value should be returned as‑is
        ConfigValue cvNull = new ConfigValue("my.prop", null, "mySource", 100);
        assertNull(cvNull.getValue());
    }
}
