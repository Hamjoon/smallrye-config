package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingInterface#getSuperTypes()}.
 */
public class ConfigMappingInterface_getSuperTypes_4_SDTest {

    // ----------------------------------------------------------------------
    // Test configuration mapping interfaces used for the test
    // ----------------------------------------------------------------------
    @ConfigMapping(prefix = "parent")
    interface ParentConfig {
        // no members needed for this test
    }

    @ConfigMapping(prefix = "child")
    interface ChildConfig extends ParentConfig {
        // no members needed for this test
    }

    // ----------------------------------------------------------------------
    // The actual test
    // ----------------------------------------------------------------------
    @Test
    public void testGetSuperTypes() {
        // Obtain the ConfigMappingInterface representations for the two interfaces
        ConfigMappingInterface parentCmi = ConfigMappingProvider.getConfigMappingInterface(ParentConfig.class);
        ConfigMappingInterface childCmi = ConfigMappingProvider.getConfigMappingInterface(ChildConfig.class);

        // Verify that the child reports the correct super‑type(s)
        ConfigMappingInterface[] superTypes = childCmi.getSuperTypes();

        // The child should have exactly one super type – the parent mapping interface
        assertThat("Child should have exactly one super type", superTypes, Matchers.arrayWithSize(1));
        assertThat("The super type should be the parent mapping interface", superTypes,
                Matchers.arrayContaining(parentCmi));
    }
}
