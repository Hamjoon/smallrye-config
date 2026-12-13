package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingObject;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

/**
 * Test that {@link ConfigMappingContext#getRootsMap()} returns a non‑null,
 * initially empty map when the context is created with empty configuration data.
 *
 * The {@code ConfigMappingContext} constructor is package‑private and requires
 * three arguments:
 * <ul>
 *   <li>a {@code SmallRyeConfig} instance (mocked for the purpose of the test)</li>
 *   <li>a {@code Map<String, List<Class<?>>>} representing the config‑class mapping</li>
 *   <li>a {@code Map<String, Map<String, Set<String>>>} representing the config‑mapping metadata</li>
 * </ul>
 *
 * By supplying empty maps we can verify the default state of the roots map.
 */
public class ConfigMappingContext_getRootsMap_9_STest {

    @Test
    public void testGetRootsMap() {
        // --------------------------------------------------------------------
        // Arrange – create a minimal context with empty configuration data.
        // --------------------------------------------------------------------
        SmallRyeConfig config = mock(SmallRyeConfig.class);

        // Empty map: config name -> list of mapping classes
        Map<String, List<Class<?>>> configClassMap = new HashMap<>();

        // Empty map: config name -> (property name -> set of aliases)
        Map<String, Map<String, Set<String>>> configMappingMeta = new HashMap<>();

        // The constructor is package‑private, but we are in the same package,
        // so we can call it directly.
        ConfigMappingContext context = new ConfigMappingContext(
                config,
                configClassMap,
                configMappingMeta
        );

        // --------------------------------------------------------------------
        // Act – retrieve the roots map.
        // --------------------------------------------------------------------
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();

        // --------------------------------------------------------------------
        // Assert – the map must be non‑null and empty for a fresh context.
        // --------------------------------------------------------------------
        assertNotNull("The roots map must not be null", rootsMap);
        assertTrue("The roots map must be empty for a freshly created context", rootsMap.isEmpty());
    }
}
