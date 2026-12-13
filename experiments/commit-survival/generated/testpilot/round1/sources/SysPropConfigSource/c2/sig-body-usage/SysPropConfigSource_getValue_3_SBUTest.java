package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class SysPropConfigSource_getValue_3_SBUTest {

    @Test
    public void testGetValue() {
        final String key = "sbtest.sysprop.key";
        final String expected = "sbtestValue";

        // Preserve any existing value for the key
        final String original = System.getProperty(key);
        try {
            // Set the system property and verify retrieval
            System.setProperty(key, expected);
            SysPropConfigSource source = new SysPropConfigSource();
            assertEquals("The value returned should match the system property", expected, source.getValue(key));

            // Verify that a non‑existent property yields null
            assertNull("Non‑existent property should return null", source.getValue("sbtest.non.existent"));
        } finally {
            // Restore the original state
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
