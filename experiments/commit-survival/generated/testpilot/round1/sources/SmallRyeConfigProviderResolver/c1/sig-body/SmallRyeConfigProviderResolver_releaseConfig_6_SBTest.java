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
        // Arrange: create resolver and a mock Config instance
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        Config mockConfig = Mockito.mock(Config.class);
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // Use reflection to obtain the private map `configsForClassLoader`
        Field field = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ClassLoader, Config> configsForClassLoader = (Map<ClassLoader, Config>) field.get(resolver);

        // Populate the map with the mock config
        synchronized (configsForClassLoader) {
            configsForClassLoader.put(cl, mockConfig);
        }

        // Verify the map contains the config before release
        assertTrue("Map should contain the mock config before release", configsForClassLoader.containsValue(mockConfig));

        // Act: release the config
        resolver.releaseConfig(mockConfig);

        // Assert: the config has been removed from the map
        assertFalse("Map should not contain the mock config after release", configsForClassLoader.containsValue(mockConfig));
    }
}
