package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingProvider;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getSuperTypes_5_SDTest {

    @ConfigMapping(prefix = "parent")
    interface ParentConfig {
        String parentValue();
    }

    @ConfigMapping(prefix = "child")
    interface ChildConfig extends ParentConfig {
        String childValue();
    }

    @Test
    public void testGetSuperTypes() {
        // Obtain the ConfigMappingInterface representation for the child interface
        ConfigMappingInterface childMapping = ConfigMappingProvider.getMappingInterface(ChildConfig.class);
        ConfigMappingInterface[] childSupers = childMapping.getSuperTypes();

        // The child should have exactly one super‑type: ParentConfig
        assertNotNull("Super‑type array must not be null", childSupers);
        assertEquals("Child should have one super‑type", 1, childSupers.length);
        assertEquals("Super‑type should be ParentConfig",
                ParentConfig.class,
                childSupers[0].getInterfaceClass());

        // The parent interface has no super‑types (apart from Object)
        ConfigMappingInterface parentMapping = ConfigMappingProvider.getMappingInterface(ParentConfig.class);
        ConfigMappingInterface[] parentSupers = parentMapping.getSuperTypes();
        assertNotNull("Super‑type array for parent must not be null", parentSupers);
        assertEquals("Parent should have no super‑types", 0, parentSupers.length);
    }
}
