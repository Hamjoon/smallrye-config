package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingObject;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingContext_getRootsMap_9_STest {

    @Test
    public void testGetRootsMap() {
        // ConfigMappingContext has package‑private visibility for its constructor,
        // therefore the test class lives in the same package and can instantiate it directly.
        ConfigMappingContext context = new ConfigMappingContext();

        // The roots map should be non‑null and initially empty.
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();

        assertNotNull("The roots map must not be null", rootsMap);
        assertTrue("The roots map must be empty for a freshly created context", rootsMap.isEmpty());
    }
}
