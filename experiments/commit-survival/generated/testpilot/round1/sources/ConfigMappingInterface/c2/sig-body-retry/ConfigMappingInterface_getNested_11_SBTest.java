package io.smallrye.config;

import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getNested()}.
 */
public class ConfigMappingInterface_getNested_11_SBTest {

    @Test
    public void testGetNested() {
        // Create a mock that calls real default methods.
        ConfigMappingInterface configMapping = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);

        // Stub the required abstract method(s) so that the default implementation can run.
        // The default {@code getNested()} implementation uses {@code getProperties()},
        // which returns an array of {@link ConfigMappingInterface.Property}.
        Mockito.when(configMapping.getProperties())
               .thenReturn(new ConfigMappingInterface.Property[0]);

        // Invoke the method under test.
        List<ConfigMappingInterface> nested = configMapping.getNested();

        // Verify the result – with no properties there should be no nested mappings.
        assertNotNull("The returned list must not be null", nested);
        assertTrue("The returned list should be empty when there are no nested mappings", nested.isEmpty());
    }
}
