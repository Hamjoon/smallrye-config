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
public class SysPropConfigSource_getPropertyNames_2_SUTest {

    @Test
    public void testGetPropertyNames() {
        // Unique property names to avoid clashing with existing system properties
        final String prop1 = "io.smallrye.config.test.prop1";
        final String prop2 = "io.smallrye.config.test.prop2";

        // Preserve any existing values so we can restore them after the test
        final String oldValue1 = System.getProperty(prop1);
        final String oldValue2 = System.getProperty(prop2);

        try {
            // Set the test properties
            System.setProperty(prop1, "value1");
            System.setProperty(prop2, "value2");

            // Create the config source under test
            SysPropConfigSource source = new SysPropConfigSource();

            // Retrieve the property names
            Set<String> names = source.getPropertyNames();

            // Verify that both test properties are present
            assertThat("Property names should contain the first test property",
                    names, Matchers.hasItem(prop1));
            assertThat("Property names should contain the second test property",
                    names, Matchers.hasItem(prop2));

            // Additionally, ensure the set is not empty and is a proper Set implementation
            assertFalse("The returned set of property names should not be empty", names.isEmpty());
            assertTrue("The returned collection should be a Set", names instanceof Set);
        } finally {
            // Restore original system properties (or clear them if they were not set before)
            if (oldValue1 != null) {
                System.setProperty(prop1, oldValue1);
            } else {
                System.clearProperty(prop1);
            }
            if (oldValue2 != null) {
                System.setProperty(prop2, oldValue2);
            } else {
                System.clearProperty(prop2);
            }
        }
    }
}
