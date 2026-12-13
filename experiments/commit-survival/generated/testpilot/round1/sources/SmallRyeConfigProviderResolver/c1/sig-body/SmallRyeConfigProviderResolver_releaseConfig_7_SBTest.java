package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests the {@code releaseConfig(ClassLoader)} method of {@link SmallRyeConfigProviderResolver}.
 * The test verifies that a configuration associated with a given {@link ClassLoader}
 * is removed from the internal {@code configsForClassLoader} map after the method is invoked.
 */
public class SmallRyeConfigProviderResolver_releaseConfig_7_SBTest {

    @Test
    public void testReleaseConfig() throws Exception {
        // Arrange: create a resolver and obtain a config for the current class loader
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        // Trigger creation of a Config instance for this class loader
        resolver.getConfig(cl);

        // Use reflection to access the private map that stores the configs per class loader
        Field mapField = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ClassLoader, ?> configMap = (Map<ClassLoader, ?>) mapField.get(resolver);

        // Verify that the map now contains an entry for the (real) class loader
        assertEquals("Map should contain exactly one entry after getConfig()", 1, configMap.size());
        assertTrue("Map should contain the current class loader as a key",
                configMap.containsKey(resolver.getRealClassLoader(cl)));

        // Act: release the config for the same class loader
        resolver.releaseConfig(cl);

        // Assert: the map should be empty after releaseConfig
        assertEquals("Map should be empty after releaseConfig()", 0, configMap.size());
    }
}
