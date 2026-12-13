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
        // Preserve any existing values for the test keys
        String originalValue1 = System.getProperty("test.prop1");
        String originalValue2 = System.getProperty("test.prop2");

        try {
            // Set known system properties
            System.setProperty("test.prop1", "value1");
            System.setProperty("test.prop2", "value2");

            // Create the config source under test
            SysPropConfigSource source = new SysPropConfigSource();

            // Retrieve the property names
            Set<String> names = source.getPropertyNames();

            // Verify that the set contains the keys we added
            assertThat(names, Matchers.hasItems("test.prop1", "test.prop2"));

            // Verify that a random key that was not set is not present
            assertFalse("Unexpected property name found", names.contains("non.existent.prop"));
        } finally {
            // Clean up: restore original values or clear the test properties
            if (originalValue1 != null) {
                System.setProperty("test.prop1", originalValue1);
            } else {
                System.clearProperty("test.prop1");
            }
            if (originalValue2 != null) {
                System.setProperty("test.prop2", originalValue2);
            } else {
                System.clearProperty("test.prop2");
            }
        }
    }
}
