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
        final String testKey = "test.syspropconfigsource.prop";
        final String testValue = "someValue";

        // Preserve any existing value for the test key
        final String original = System.getProperty(testKey);
        try {
            // Set a known system property
            System.setProperty(testKey, testValue);

            // Create the config source under test
            SysPropConfigSource source = new SysPropConfigSource();

            // Retrieve the property names
            Set<String> names = source.getPropertyNames();

            // Verify that the set contains the test key
            assertNotNull("Property names set must not be null", names);
            assertThat("Property names should contain the test key", names, Matchers.hasItem(testKey));

            // Optionally verify that the set is not empty (since we added a property)
            assertFalse("Property names set should not be empty", names.isEmpty());

        } finally {
            // Restore the original system property state
            if (original != null) {
                System.setProperty(testKey, original);
            } else {
                System.clearProperty(testKey);
            }
        }
    }
}
