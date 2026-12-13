package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.Property;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigMappingInterface#getClassInternalName()}.
 */
public class ConfigMappingInterface_getClassInternalName_10_STest {

    /**
     * A dummy configuration mapping used only for the purpose of this test.
     */
    @ConfigMapping(prefix = "dummy")
    static interface DummyConfig {
        // no members required
    }

    @Test
    public void testGetClassInternalName() {
        // Directly instantiate the final ConfigMappingInterface using its package‑private constructor.
        ConfigMappingInterface mapping = new ConfigMappingInterface(
                DummyConfig.class,
                new ConfigMappingInterface[0],   // no parent mappings
                new Property[0]                  // no properties
        );

        // The expected internal name is the binary name of DummyConfig with '.' replaced by '/'
        String expected = DummyConfig.class.getName().replace('.', '/');

        // Invoke the method under test
        String actual = mapping.getClassInternalName();

        // Verify that the returned value matches the expectation
        assertEquals("The internal class name should be the binary name with '/' separators",
                expected, actual);
    }
}
