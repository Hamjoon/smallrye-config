package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#releaseConfig(Config)}.
 */
public class SmallRyeConfigProviderResolver_releaseConfig_6_SBTest {

    @Test
    public void testReleaseConfig() throws Exception {
        // Arrange
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        Config mockConfig = Mockito.mock(Config.class);
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // Register the mock config so it is stored in the internal map
        resolver.registerConfig(mockConfig, cl);

        // Use reflection to obtain the private map that holds the configs per ClassLoader
        Field mapField = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ClassLoader, Config> configsMap = (Map<ClassLoader, Config>) mapField.get(resolver);

        // Verify that the map contains the registered config
        assertTrue("Config should be present before release", configsMap.containsValue(mockConfig));

        // Act
        resolver.releaseConfig(mockConfig);

        // Assert
        assertFalse("Config should have been removed after release", configsMap.containsValue(mockConfig));
    }
}
