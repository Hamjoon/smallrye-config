package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

public class SysPropConfigSource_getValue_3_SBTest {

    @Test
    public void testGetValue() {
        final String existingKey = "test.prop";
        final String existingValue = "value123";
        final String missingKey = "non.existing.prop";

        // Preserve any existing value for the test key
        String original = System.getProperty(existingKey);
        try {
            // Set up the property we want to read
            System.setProperty(existingKey, existingValue);

            SysPropConfigSource source = new SysPropConfigSource();

            // Verify that the value is correctly retrieved
            assertEquals(existingValue, source.getValue(existingKey));

            // Verify that a missing property returns null
            assertNull(source.getValue(missingKey));
        } finally {
            // Restore the original system property state
            if (original != null) {
                System.setProperty(existingKey, original);
            } else {
                System.clearProperty(existingKey);
            }
        }
    }
}
