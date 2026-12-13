package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class SysPropConfigSource_getValue_3_STest {

    @Test
    public void testGetValue() {
        final String existingKey = "sysprop.test.key";
        final String existingValue = "expectedValue";

        // set a system property that the source should read
        System.setProperty(existingKey, existingValue);
        try {
            SysPropConfigSource source = new SysPropConfigSource();

            // the source must return the value for a known key
            assertEquals("The value returned for an existing key should match the system property",
                    existingValue, source.getValue(existingKey));

            // and must return null for an unknown key
            assertNull("The value for an unknown key should be null",
                    source.getValue("sysprop.test.unknown"));
        } finally {
            // clean up the system property to avoid side‑effects for other tests
            System.clearProperty(existingKey);
        }
    }
}
