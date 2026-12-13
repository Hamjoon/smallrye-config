package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class SysPropConfigSource_getValue_3_SBUTest {

    @Test
    public void testGetValue() {
        final String key = "my.test.property";
        final String expected = "testValue";

        // Ensure a clean state before the test
        System.clearProperty(key);
        SysPropConfigSource source = new SysPropConfigSource();

        // Property not set → should return null
        assertNull("Expected null when property is not defined", source.getValue(key));

        // Set the system property and verify the value is returned
        System.setProperty(key, expected);
        assertEquals("Expected the system property value to be returned", expected, source.getValue(key));

        // Clean up and verify the property is no longer visible
        System.clearProperty(key);
        assertNull("Expected null after clearing the property", source.getValue(key));
    }
}
