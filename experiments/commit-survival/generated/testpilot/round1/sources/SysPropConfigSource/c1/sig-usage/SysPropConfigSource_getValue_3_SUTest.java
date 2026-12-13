package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class SysPropConfigSource_getValue_3_SUTest {

    @Test
    public void testGetValue() {
        final String key = "sysprop.test.key";
        final String value = "testValue";

        // Preserve any existing value for the key
        final String original = System.getProperty(key);
        try {
            // Set the system property and verify getValue returns it
            System.setProperty(key, value);
            SysPropConfigSource source = new SysPropConfigSource();
            assertEquals("The value returned by getValue should match the system property", value, source.getValue(key));

            // Remove the property and verify getValue returns null
            System.clearProperty(key);
            assertNull("When the system property is not set, getValue should return null", source.getValue(key));
        } finally {
            // Restore the original value (if any) to avoid side‑effects for other tests
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
