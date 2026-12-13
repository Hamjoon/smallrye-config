package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class SysPropConfigSource_getValue_3_SUTest {

    @Test
    public void testGetValue() {
        final String key = "sysprop.test.key";
        final String expected = "someValue";

        // Preserve any existing value for the key so we don't affect other tests / the environment
        final String original = System.getProperty(key);
        try {
            // Set the system property that the SysPropConfigSource should read
            System.setProperty(key, expected);

            // Create the source under test
            SysPropConfigSource source = new SysPropConfigSource();

            // Verify that the value is correctly retrieved
            assertEquals("The value returned by getValue should match the system property",
                    expected, source.getValue(key));

            // Verify that a non‑existent property yields null
            assertNull("getValue should return null for unknown property names",
                    source.getValue("non.existent.property"));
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
