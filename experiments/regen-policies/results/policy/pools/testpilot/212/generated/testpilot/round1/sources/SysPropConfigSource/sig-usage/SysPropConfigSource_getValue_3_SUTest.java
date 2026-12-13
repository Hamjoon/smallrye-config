package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class SysPropConfigSource_getValue_3_SUTest {

    @Test
    public void testGetValue() {
        final String testKey = "io.smallrye.config.test.prop";
        final String testValue = "expectedValue";

        // Preserve any existing value for the test key
        final String original = System.getProperty(testKey);
        try {
            // Set the system property before creating the config source
            System.setProperty(testKey, testValue);

            // Create the SysPropConfigSource instance
            SysPropConfigSource source = new SysPropConfigSource();

            // Verify that the value is correctly retrieved
            assertEquals("The value returned by getValue should match the system property",
                    testValue, source.getValue(testKey));

            // Verify that a non‑existent property returns null
            assertNull("getValue should return null for unknown property names",
                    source.getValue("io.smallrye.config.non.existent"));
        } finally {
            // Restore the original system property state
            if (original != null) {
                System.setProperty(testKey, original);
            } else {
                System.clearProperty(testKey);
            }
        }
    }
}
