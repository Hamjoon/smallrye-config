package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_releaseConfig_6_SBTest {

    @Test
    public void testReleaseConfig() throws Exception {
        // Arrange: create resolver and two mock Config instances
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        Config configToRelease = Mockito.mock(Config.class);
        Config otherConfig = Mockito.mock(Config.class);
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // Use reflection to obtain the internal map (it is private in the production code)
        Field mapField = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ClassLoader, Config> internalMap = (Map<ClassLoader, Config>) mapField.get(resolver);

        // Populate the map with both configs
        internalMap.put(cl, configToRelease);
        // Simulate a second entry with a different class loader to ensure only the matching value is removed
        ClassLoader otherCl = new ClassLoader() {};
        internalMap.put(otherCl, otherConfig);

        // Verify pre‑condition
        assertTrue(internalMap.containsValue(configToRelease));
        assertTrue(internalMap.containsValue(otherConfig));

        // Act: release the first config
        resolver.releaseConfig(configToRelease);

        // Assert: the released config is no longer present, but the other one stays
        assertFalse("Released config should have been removed", internalMap.containsValue(configToRelease));
        assertTrue("Other config must remain untouched", internalMap.containsValue(otherConfig));
        // Also ensure the entry for the original class loader is gone
        assertNull("Entry for original class loader should be removed", internalMap.get(cl));
        // And the other entry is still there
        assertEquals(otherConfig, internalMap.get(otherCl));
    }
}
