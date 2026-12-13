package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class SysPropConfigSource_getValue_3_SUTest {

    @Test
    public void testGetValue() {
        final String key = "sysprop.test.key";
        final String expected = "syspropTestValue";

        // Ensure a clean state before the test
        System.clearProperty(key);
        try {
            // Set the system property that the SysPropConfigSource should read
            System.setProperty(key, expected);

            // Create the source under test
            SysPropConfigSource source = new SysPropConfigSource();

            // Verify that the value is correctly retrieved
            assertEquals("The value returned by getValue should match the system property",
                    expected, source.getValue(key));

            // Verify that a non‑existent property yields null
            assertNull("getValue should return null for unknown keys", source.getValue("non.existent.key"));
        } finally {
            // Clean up the system property to avoid side effects on other tests
            System.clearProperty(key);
        }
    }
}
