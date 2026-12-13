package io.smallrye.config;

// imports required for the test
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the {@code ConfigMappingInterface#getProperties(ConfigMappingInterface)} static method.
 */
public class ConfigMappingInterface_getProperties_19_SBDUTest {

    /**
     * A minimal config‑mapping interface used only for the test.
     * It is annotated with {@link ConfigMapping} so that the static method can
     * retrieve the naming strategy without encountering a {@code NullPointerException}.
     */
    @ConfigMapping(prefix = "dummy", namingStrategy = NamingStrategy.KEBAB_CASE)
    interface DummyConfig extends ConfigMappingInterface {
        // No property methods – the mapping is intentionally empty.
    }

    /**
     * Simple concrete implementation of {@link DummyConfig}. No behaviour is required;
     * the class exists solely so that we can instantiate an object to pass to the
     * {@code getProperties} method.
     */
    static class DummyConfigImpl implements DummyConfig {
        // No additional implementation needed.
    }

    @Test
    public void testGetProperties() {
        // ------------------------------------------------------------
        // Arrange – create a concrete instance of the dummy config mapping.
        // ------------------------------------------------------------
        DummyConfig configMapping = new DummyConfigImpl();

        // ------------------------------------------------------------
        // Act – invoke the method under test.
        // ------------------------------------------------------------
        Map<Class<?>, Map<String, Map<String, Property>>> result =
                ConfigMappingInterface.getProperties(configMapping);

        // ------------------------------------------------------------
        // Assert – the result must be a non‑null, empty map because the
        // dummy mapping does not declare any properties.
        // ------------------------------------------------------------
        assertNotNull("The returned map must not be null", result);
        assertTrue("The returned map should be empty for a config without properties", result.isEmpty());
    }
}
