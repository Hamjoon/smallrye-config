package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class SysPropConfigSource_getValue_3_STest {

    @Test
    public void testGetValue() {
        final String key = "sysprop.test.key";
        final String expected = "testValue";

        // Set a system property that the SysPropConfigSource should read
        System.setProperty(key, expected);
        try {
            SysPropConfigSource source = new SysPropConfigSource();

            // Verify that the value is correctly retrieved
            assertEquals("The value returned should match the system property", expected, source.getValue(key));

            // Verify that a non‑existent key yields null
            assertNull("A missing property should return null", source.getValue("non.existent.key"));
        } finally {
            // Clean up the system property to avoid side effects on other tests
            System.clearProperty(key);
        }
    }
}
