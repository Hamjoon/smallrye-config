package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class SysPropConfigSource_getValue_3_STest {

    @Test
    public void testGetValue() {
        final String existingKey = "my.test.key";
        final String existingValue = "myValue";

        // Preserve any existing value for the key so we can restore it after the test
        final String previous = System.getProperty(existingKey);
        System.setProperty(existingKey, existingValue);

        try {
            SysPropConfigSource source = new SysPropConfigSource();

            // Verify that the value for an existing system property is returned correctly
            assertEquals("The returned value should match the system property value",
                    existingValue, source.getValue(existingKey));

            // Verify that a non‑existent property yields null
            assertNull("A missing property should return null",
                    source.getValue("non.existent.key"));
        } finally {
            // Restore the original system property state
            if (previous != null) {
                System.setProperty(existingKey, previous);
            } else {
                System.clearProperty(existingKey);
            }
        }
    }
}
