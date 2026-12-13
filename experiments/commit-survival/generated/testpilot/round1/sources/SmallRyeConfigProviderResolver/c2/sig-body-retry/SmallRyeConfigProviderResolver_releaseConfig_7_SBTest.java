package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#releaseConfig(ClassLoader)}.
 */
public class SmallRyeConfigProviderResolver_releaseConfig_7_SBTest {

    @Test
    public void testReleaseConfig() {
        // Arrange: create resolver and inject a mock Config for a custom ClassLoader
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Obtain the private map that holds the configs per ClassLoader
        Map<ClassLoader, Config> configsMap;
        try {
            Field field = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<ClassLoader, Config> map = (Map<ClassLoader, Config>) field.get(resolver);
            configsMap = map;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access configsForClassLoader field: " + e);
            return; // unreachable, but required for compilation
        }

        // Use a distinct ClassLoader instance to avoid colliding with the system loader
        ClassLoader customLoader = new ClassLoader(this.getClass().getClassLoader()) {
        };
        Config mockConfig = Mockito.mock(Config.class);

        // Populate the map manually (simulating a prior getConfig call)
        synchronized (configsMap) {
            configsMap.put(customLoader, mockConfig);
        }

        // Pre‑condition: the map contains the entry
        assertThat(configsMap, Matchers.aMapWithSize(1));
        assertTrue("Map should contain the custom loader before release", configsMap.containsKey(customLoader));

        // Act: release the config for the custom ClassLoader
        resolver.releaseConfig(customLoader);

        // Assert: the entry has been removed
        assertThat(configsMap, Matchers.anEmptyMap());
        assertFalse("Map should not contain the custom loader after release", configsMap.containsKey(customLoader));
    }
}
