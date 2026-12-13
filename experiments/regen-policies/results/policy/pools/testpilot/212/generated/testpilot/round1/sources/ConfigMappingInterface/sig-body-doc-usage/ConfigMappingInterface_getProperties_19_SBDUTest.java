package io.smallrye.config;

// imports required for the test
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;

/**
 * Tests the {@code ConfigMappingInterface#getProperties(ConfigMappingInterface)} static method.
 */
public class ConfigMappingInterface_getProperties_19_SBDUTest {

    @Test
    public void testGetProperties() {
        // ------------------------------------------------------------
        // Arrange – create a mock ConfigMappingInterface that returns a
        // simple naming strategy. No other behaviour is required because
        // the static method only inspects the naming strategy when the
        // supplied mapping does not contain any property metadata.
        // ------------------------------------------------------------
        ConfigMappingInterface configMapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(configMapping.getNamingStrategy()).thenReturn(NamingStrategy.KEBAB_CASE);

        // ------------------------------------------------------------
        // Act – invoke the method under test.
        // ------------------------------------------------------------
        Map<Class<?>, Map<String, Map<String, Property>>> result =
                ConfigMappingInterface.getProperties(configMapping);

        // ------------------------------------------------------------
        // Assert – the result must be a non‑null, empty map (the mock does
        // not describe any properties). Also verify that the naming
        // strategy was queried.
        // ------------------------------------------------------------
        assertNotNull("The returned map must not be null", result);
        assertTrue("The returned map should be empty for a mock without properties", result.isEmpty());

        // Verify interaction with the mock
        Mockito.verify(configMapping, Mockito.atLeastOnce()).getNamingStrategy();
    }
}
