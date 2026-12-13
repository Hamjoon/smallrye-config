package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;

/**
 * Tests for {@link SysPropConfigSource#getPropertyNames()}.
 */
public class SysPropConfigSource_getPropertyNames_2_STest {

    @Test
    public void testGetPropertyNames() {
        // Keys that we will add for the purpose of this test
        final String key1 = "test.sysprop.key1";
        final String key2 = "test.sysprop.key2";

        // Preserve any existing values so we can restore them after the test
        final String oldValue1 = System.getProperty(key1);
        final String oldValue2 = System.getProperty(key2);

        try {
            // Set the test properties
            System.setProperty(key1, "value1");
            System.setProperty(key2, "value2");

            // Create the config source (it reads from System.getProperties())
            SysPropConfigSource source = new SysPropConfigSource();

            // Retrieve the property names
            Set<String> names = source.getPropertyNames();

            // Verify that the set contains the keys we just added
            assertNotNull("Property names set should not be null", names);
            assertThat("Property names should contain the test keys",
                    names, Matchers.hasItems(key1, key2));

            // Also verify that the set is not empty
            assertFalse("Property names set should not be empty", names.isEmpty());

        } finally {
            // Clean up: restore original values or clear the properties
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
