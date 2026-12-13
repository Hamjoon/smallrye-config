package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getSuperTypes_3_SBTest {

    // Simple config‑mapping interfaces used only for the test
    @ConfigMapping(prefix = "super")
    interface SuperConfig {}

    @ConfigMapping(prefix = "sub")
    interface SubConfig extends SuperConfig {}

    @Test
    public void testGetSuperTypes() throws Exception {
        // Obtain the @ConfigMapping annotation instances from the interfaces
        ConfigMapping superAnnotation = SuperConfig.class.getAnnotation(ConfigMapping.class);
        ConfigMapping subAnnotation   = SubConfig.class.getAnnotation(ConfigMapping.class);

        // Build a ConfigMappingInterface for the super type (no super‑types of its own)
        ConfigMappingInterface superCmi = new ConfigMappingInterface(
                SuperConfig.class,          // the interface class
                superAnnotation,           // its @ConfigMapping annotation
                new ConfigMappingInterface[0]   // empty super‑type array
        );

        // Build a ConfigMappingInterface for the sub type, referencing the previously created superCmi
        ConfigMappingInterface subCmi = new ConfigMappingInterface(
                SubConfig.class,           // the interface class
                subAnnotation,            // its @ConfigMapping annotation
                new ConfigMappingInterface[] { superCmi } // one direct super‑type
        );

        // ---- Assertions for the super type ----
        ConfigMappingInterface[] superSuperTypes = superCmi.getSuperTypes();
        assertNotNull("Super type's super‑type array must not be null", superSuperTypes);
        assertEquals("Super type should have no super‑types", 0, superSuperTypes.length);

        // ---- Assertions for the sub type ----
        ConfigMappingInterface[] subSuperTypes = subCmi.getSuperTypes();
        assertNotNull("Sub type's super‑type array must not be null", subSuperTypes);
        assertEquals("Sub type should have exactly one super‑type", 1, subSuperTypes.length);
        assertSame("The super‑type returned must be the one we supplied", superCmi, subSuperTypes[0]);
    }
}
