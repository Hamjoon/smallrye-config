package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the default implementation of {@link ConfigurableConfigSource#getValue(String)}.
 * The method is expected to return {@code null} for any supplied property name.
 */
public class ConfigurableConfigSource_getValue_3_SBTest {

    @Test
    public void testGetValue() {
        // Create a mock that calls real methods (so we get the default implementation)
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class, Mockito.CALLS_REAL_METHODS);

        // Exercise the method with an arbitrary property name
        String value = source.getValue("some.property.name");

        // The default implementation returns null
        assertNull("The default getValue implementation should return null", value);
    }
}
