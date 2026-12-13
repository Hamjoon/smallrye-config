package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigurableConfigSource#getPropertyNames()}.
 * The default implementation is expected to return an empty {@link Set}.
 */
public class ConfigurableConfigSource_getPropertyNames_2_SBTest {

    @Test
    public void testGetPropertyNames() {
        // Create a mock that calls real methods – this lets us exercise the default implementation
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class, Mockito.CALLS_REAL_METHODS);

        // Invoke the method under test
        Set<String> propertyNames = source.getPropertyNames();

        // Verify the contract of the default implementation
        assertNotNull("The returned set must not be null", propertyNames);
        assertTrue("The default implementation should return an empty set", propertyNames.isEmpty());
    }
}
