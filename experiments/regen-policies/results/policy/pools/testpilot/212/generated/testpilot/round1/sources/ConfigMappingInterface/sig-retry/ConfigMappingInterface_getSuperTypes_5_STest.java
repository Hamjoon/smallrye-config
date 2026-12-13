package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingInterface#getSuperTypes()}.
 */
public class ConfigMappingInterface_getSuperTypes_5_STest {

    // -----------------------------------------------------------------------
    // Test interfaces used for the test
    // -----------------------------------------------------------------------
    @ConfigMapping(prefix = "base")
    interface BaseConfig {
        String name();
    }

    @ConfigMapping(prefix = "child")
    interface ChildConfig extends BaseConfig {
        int age();
    }

    @Test
    public void testGetSuperTypes() {
        // Obtain the ConfigMapping annotation from the child interface
        ConfigMapping childMapping = ChildConfig.class.getAnnotation(ConfigMapping.class);
        assertNotNull("ChildConfig must be annotated with @ConfigMapping", childMapping);

        // Build the ConfigMappingInterface representation for the child interface
        ConfigMappingInterface childCmi = ConfigMappingInterface.of(ChildConfig.class,
                childMapping,
                ConfigMessages.msg());

        // Verify that the super‑type information is correctly resolved
        ConfigMappingInterface[] superTypes = childCmi.getSuperTypes();

        // The child interface extends exactly one @ConfigMapping interface (BaseConfig)
        assertNotNull("Super types array must not be null", superTypes);
        assertEquals("ChildConfig should have exactly one super type", 1, superTypes.length);

        // The returned super type must correspond to BaseConfig
        ConfigMappingInterface superBaseCmi = superTypes[0];
        assertEquals("The super type should be BaseConfig", BaseConfig.class, superBaseCmi.getInterfaceClass());

        // Additionally, ensure that BaseConfig itself reports no super types
        ConfigMapping baseMapping = BaseConfig.class.getAnnotation(ConfigMapping.class);
        ConfigMappingInterface baseCmi = ConfigMappingInterface.of(BaseConfig.class,
                baseMapping,
                ConfigMessages.msg());
        assertThat("BaseConfig should have no super types",
                baseCmi.getSuperTypes(),
                Matchers.emptyArray());
    }
}
