package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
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

    /**
     * Concrete subclass of {@link ConfigMappingInterface} that simply forwards the
     * {@code DummyConfig} class to the superclass constructor.
     */
    static class DummyConfigMapping extends ConfigMappingInterface {
        DummyConfigMapping() {
            super(DummyConfig.class);
        }
    }

    @Test
    public void testGetClassInternalName() {
        // Create an instance of the concrete subclass
        ConfigMappingInterface mapping = new DummyConfigMapping();

        // The expected internal name is the binary name of DummyConfig with '.' replaced by '/'
        String expected = DummyConfig.class.getName().replace('.', '/');

        // Invoke the method under test
        String actual = mapping.getClassInternalName();

        // Verify that the returned value matches the expectation
        assertEquals("The internal class name should be the binary name with '/' separators",
                expected, actual);
    }
}
