package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Set;

/**
 * Tests the default implementation of {@link ConfigurableConfigSource#getPropertyNames()}.
 * The method is expected to return a non‑null, mutable but initially empty {@link Set}.
 */
public class ConfigurableConfigSource_getPropertyNames_2_SBTest {

    @Test
    public void testGetPropertyNames() {
        // Create an anonymous concrete instance of ConfigurableConfigSource.
        // No override of getPropertyNames() – we want to test the default behaviour.
        ConfigurableConfigSource source = new ConfigurableConfigSource() {
            // No additional implementation required for this test.
        };

        // Invoke the method under test.
        Set<String> propertyNames = source.getPropertyNames();

        // Verify that the returned set is non‑null.
        assertNotNull("The returned Set must not be null", propertyNames);

        // Verify that the default implementation returns an empty Set.
        assertTrue("The default Set should be empty", propertyNames.isEmpty());

        // Verify that the Set is mutable (the default implementation returns a HashSet).
        propertyNames.add("dummy.key");
        assertTrue("The Set should contain the added element", propertyNames.contains("dummy.key"));
    }
}
