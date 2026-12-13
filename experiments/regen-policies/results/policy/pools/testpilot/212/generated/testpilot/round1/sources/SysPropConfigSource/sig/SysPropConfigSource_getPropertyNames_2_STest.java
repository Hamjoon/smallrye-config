package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

public class SysPropConfigSource_getPropertyNames_2_STest {

    @Test
    public void testGetPropertyNames() {
        final String key1 = "test.prop1";
        final String key2 = "test.prop2";
        final String value1 = "value1";
        final String value2 = "value2";

        // Preserve any existing values so we can restore them after the test
        final String oldValue1 = System.getProperty(key1);
        final String oldValue2 = System.getProperty(key2);

        try {
            // Set the test properties
            System.setProperty(key1, value1);
            System.setProperty(key2, value2);

            // Create the config source and retrieve the property names
            SysPropConfigSource source = new SysPropConfigSource();
            Set<String> names = source.getPropertyNames();

            // Basic sanity checks
            assertNotNull("Property names set should not be null", names);
            assertTrue("Set should contain key1", names.contains(key1));
            assertTrue("Set should contain key2", names.contains(key2));

            // The set should contain at least the two keys we added
            assertThat("Set size should be >= 2", names.size(), Matchers.greaterThanOrEqualTo(2));

            // A key that was never set must not be present
            assertFalse("Set should not contain an unknown key", names.contains("non.existent.key"));
        } finally {
            // Restore original system properties
            if (oldValue1 != null) {
                System.setProperty(key1, oldValue1);
            } else {
                System.clearProperty(key1);
            }
            if (oldValue2 != null) {
                System.setProperty(key2, oldValue2);
            } else {
                System.clearProperty(key2);
            }
        }
    }
}
