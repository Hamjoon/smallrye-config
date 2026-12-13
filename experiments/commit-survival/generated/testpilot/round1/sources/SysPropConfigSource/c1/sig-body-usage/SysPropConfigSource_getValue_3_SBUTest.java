package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class SysPropConfigSource_getValue_3_SBUTest {

    @Test
    public void testGetValue() {
        final String key = "sysprop.test.key";
        final String expected = "syspropTestValue";

        // Preserve any existing value for the key so we can restore it after the test
        final String original = System.getProperty(key);
        try {
            // Set the system property that we want to read
            System.setProperty(key, expected);

            // Create the config source under test
            SysPropConfigSource source = new SysPropConfigSource();

            // Verify that the value is correctly retrieved
            assertEquals("The returned value should match the system property value", expected, source.getValue(key));

            // Verify that a non‑existent property returns null
            assertNull("Non‑existent property should return null", source.getValue("non.existent.property"));
        } finally {
            // Restore the original system property state
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
