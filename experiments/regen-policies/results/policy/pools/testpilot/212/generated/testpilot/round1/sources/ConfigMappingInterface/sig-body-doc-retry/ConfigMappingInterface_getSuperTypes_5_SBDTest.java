package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getSuperTypes_5_SBDTest {

    @ConfigMapping(prefix = "base")
    public interface BaseConfig {
        // no methods – just a marker interface for the test
    }

    @ConfigMapping(prefix = "child")
    public interface ChildConfig extends BaseConfig {
        // no methods – just a marker interface for the test
    }

    @Test
    public void testGetSuperTypes() {
        // Obtain the ConfigMappingInterface representation of the child interface
        ConfigMappingInterface childCmi = ConfigMappingInterface.get(ChildConfig.class);

        // Retrieve its super‑type metadata
        ConfigMappingInterface[] superTypes = childCmi.getSuperTypes();

        // The child interface extends exactly one ConfigMapping interface (BaseConfig)
        assertNotNull("Super‑type array must not be null", superTypes);
        assertEquals("ChildConfig should have exactly one super type", 1, superTypes.length);

        // Verify that the returned super type corresponds to BaseConfig
        ConfigMappingInterface baseCmi = superTypes[0];
        assertEquals("The super type should be BaseConfig",
                BaseConfig.class, baseCmi.getJavaClass());
    }
}
