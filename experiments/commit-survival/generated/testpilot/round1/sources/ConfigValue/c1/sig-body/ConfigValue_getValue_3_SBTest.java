package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getValue_3_SBTest {

    @Test
    public void testGetValue() {
        // Normal, non‑null value
        ConfigValue cv = new ConfigValue("my.key", "myValue", "myRaw", "mySource", 100);
        assertEquals("myValue", cv.getValue());

        // Null value should be returned as‑is
        ConfigValue cvNull = new ConfigValue("null.key", null, null, "mySource", 200);
        assertNull(cvNull.getValue());
    }
}
