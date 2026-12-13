package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ConfigMappingContext#getRootsMap()}.
 * The test verifies that the method returns a non‑null map and that a freshly
 * created {@code ConfigMappingContext} contains an empty roots map.
 */
public class ConfigMappingContext_getRootsMap_11_SBTest {

    @Test
    public void testGetRootsMap() throws Exception {
        // ConfigMappingContext does not expose a public constructor in all versions,
        // therefore we obtain an instance via reflection.
        ConfigMappingContext context;
        try {
            // Try the public no‑arg constructor first (if it exists).
            context = ConfigMappingContext.class.getDeclaredConstructor().newInstance();
        } catch (NoSuchMethodException e) {
            // Fall back to a private constructor.
            java.lang.reflect.Constructor<ConfigMappingContext> ctor =
                    ConfigMappingContext.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            context = ctor.newInstance();
        }

        // The roots map must never be {@code null}.
        // The actual return type is Map<Class<?>, Map<String, ConfigMappingObject>>,
        // but we only need to know that it is a map, so we use a wildcard.
        Map<Class<?>, Map<String, ?>> rootsMap = context.getRootsMap();
        assertNotNull("getRootsMap() should never return null", rootsMap);

        // A brand‑new context has no roots registered, therefore the map must be empty.
        assertTrue("A newly created ConfigMappingContext should have an empty roots map",
                rootsMap.isEmpty());
    }
}
