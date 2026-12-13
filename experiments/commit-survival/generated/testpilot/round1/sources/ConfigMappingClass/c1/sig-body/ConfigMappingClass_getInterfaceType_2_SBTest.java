package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingClass_getInterfaceType_2_SBTest {

    // A simple dummy interface to use as the mapping type
    interface DummyConfig {}

    /**
     * Concrete subclass that forwards the constructor arguments to the
     * {@link ConfigMappingClass} super‑class.  The real {@code ConfigMappingClass}
     * does not expose a public no‑arg constructor, so we provide this thin wrapper
     * that supplies the required arguments (the second argument can be {@code null}
     * for the purpose of this test).
     */
    static class TestConfigMappingClass extends ConfigMappingClass {
        TestConfigMappingClass(Class<?> classType) {
            super(classType, null);
        }
    }

    @Test
    public void testGetInterfaceType() {
        // Create an instance of the wrapper with the dummy interface class
        ConfigMappingClass mapping = new TestConfigMappingClass(DummyConfig.class);

        // Verify that getInterfaceType returns exactly the class we supplied
        assertEquals(DummyConfig.class, mapping.getInterfaceType());
    }
}
