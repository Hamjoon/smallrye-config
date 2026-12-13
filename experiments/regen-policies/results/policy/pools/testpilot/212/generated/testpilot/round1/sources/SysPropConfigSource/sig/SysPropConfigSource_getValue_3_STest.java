package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class SysPropConfigSource_getValue_3_STest {

    @Test
    public void testGetValue() {
        final String key = "my.test.prop";
        final String value = "value123";

        // Preserve any existing value for the key
        final String original = System.getProperty(key);
        try {
            // Set the system property that the ConfigSource should read
            System.setProperty(key, value);

            // Create the config source (it reads from System.getProperties())
            SysPropConfigSource source = new SysPropConfigSource();

            // Verify that the value is returned correctly
            assertEquals("The config source should return the system property value",
                    value, source.getValue(key));

            // Verify that a non‑existent property yields null
            assertNull("A missing property should return null",
                    source.getValue("non.existent.property"));
        } finally {
            // Restore the original system property (or clear it if it was absent)
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
