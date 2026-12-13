package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingLoader_getImplementationClass_5_STest {

    // A simple valid config‑mapping interface
    @ConfigMapping(prefix = "valid")
    interface ValidConfig extends ConfigMappingObject {
        // no methods needed for this test
    }

    // A class that is NOT a config‑mapping
    static class InvalidConfig {
    }

    @Test
    public void testGetImplementationClass() {
        // ---- happy path: a valid config‑mapping interface ----
        Class<? extends ConfigMappingObject> implClass = ConfigMappingLoader.getImplementationClass(ValidConfig.class);
        assertNotNull("Implementation class should not be null for a valid config mapping", implClass);
        // The returned class must implement ConfigMappingObject
        assertTrue("Returned class must implement ConfigMappingObject",
                ConfigMappingObject.class.isAssignableFrom(implClass));
        // It must be a concrete class (not an interface or abstract)
        assertFalse("Returned class should be concrete", implClass.isInterface());
        assertFalse("Returned class should not be abstract", java.lang.reflect.Modifier.isAbstract(implClass.getModifiers()));

        // ---- error path: a non‑config‑mapping type ----
        try {
            ConfigMappingLoader.getImplementationClass(InvalidConfig.class);
            fail("Expected IllegalArgumentException for a non‑config‑mapping type");
        } catch (IllegalArgumentException expected) {
            // expected exception – optionally verify the message contains the class name
            assertTrue("Exception message should contain the invalid class name",
                    expected.getMessage().contains(InvalidConfig.class.getName()));
        }
    }
}
