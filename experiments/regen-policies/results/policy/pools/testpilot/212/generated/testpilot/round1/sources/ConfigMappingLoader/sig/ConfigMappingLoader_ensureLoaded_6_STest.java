package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.junit.Assert.assertThrows;

/**
 * Tests for {@link ConfigMappingLoader#ensureLoaded(Class)}.
 */
public class ConfigMappingLoader_ensureLoaded_6_STest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        // a simple accessor – the actual method body is irrelevant for the test
        String name();
    }

    // Not a config mapping – should cause an IllegalArgumentException
    static class NotAMapping {
    }

    @Test
    public void testEnsureLoaded() {
        // 1. Loading a valid config‑mapping interface must return a non‑null implementation.
        Object firstLoad = ConfigMappingLoader.ensureLoaded(MyConfig.class);
        assertNotNull("ensureLoaded should return a non‑null implementation for a valid mapping", firstLoad);
        // The implementation class is generated at runtime; we only check that it is not the interface itself.
        assertFalse("Returned implementation must not be the interface type itself",
                firstLoad.getClass().equals(MyConfig.class));

        // 2. Subsequent calls for the same type must return the same cached instance.
        Object secondLoad = ConfigMappingLoader.ensureLoaded(MyConfig.class);
        assertSame("ensureLoaded should cache and return the same instance for repeated calls",
                firstLoad, secondLoad);

        // 3. Passing a class that is not a @ConfigMapping should fail with IllegalArgumentException.
        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> ConfigMappingLoader.ensureLoaded(NotAMapping.class));
        assertNotNull("Exception message should be present", thrown.getMessage());
        // Optional: verify that the message mentions the problematic class name.
        assertTrue("Exception message should contain the class name",
                thrown.getMessage().contains(NotAMapping.class.getSimpleName()));
    }
}
