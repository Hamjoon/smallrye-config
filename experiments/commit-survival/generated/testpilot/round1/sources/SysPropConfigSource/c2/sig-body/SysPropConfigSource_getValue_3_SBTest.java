package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class SysPropConfigSource_getValue_3_SBTest {

    @Test
    public void testGetValue() {
        final String key = "test.prop";
        final String expectedValue = "testValue";

        // Preserve any existing value for the key so we don't affect the environment
        final String originalValue = System.getProperty(key);
        try {
            // Set the property and verify that SysPropConfigSource returns it
            System.setProperty(key, expectedValue);
            SysPropConfigSource source = new SysPropConfigSource();
            assertEquals("The value returned should match the system property that was set",
                    expectedValue, source.getValue(key));

            // Verify that a non‑existent property yields null
            assertNull("A property that is not set should return null",
                    source.getValue("non.existent.property"));
        } finally {
            // Restore the original state of the system property
            if (originalValue != null) {
                System.setProperty(key, originalValue);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
