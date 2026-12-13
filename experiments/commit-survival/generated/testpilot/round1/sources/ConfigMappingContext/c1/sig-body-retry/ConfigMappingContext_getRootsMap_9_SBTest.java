package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingObject;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigMappingContext#getRootsMap()}.
 */
public class ConfigMappingContext_getRootsMap_9_SBTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testGetRootsMap() {
        // Mock the SmallRyeConfig required by the constructor.
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);

        // The constructor also needs two maps – we can safely pass empty ones.
        Map<String, List<Class<?>>> mappingClasses = Collections.emptyMap();
        Map<String, Map<String, Set<String>>> mappingNames = Collections.emptyMap();

        // Initialise the context with the mocked config and empty maps.
        ConfigMappingContext context = new ConfigMappingContext(mockConfig, mappingClasses, mappingNames);

        // The roots map must never be null.
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsFirst = context.getRootsMap();
        assertNotNull("The roots map returned by getRootsMap() must not be null", rootsFirst);

        // When a context is freshly created it contains no root entries.
        assertTrue("A newly created ConfigMappingContext should have an empty roots map",
                rootsFirst.isEmpty());

        // Subsequent calls must return the exact same map instance (the method is a simple getter).
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsSecond = context.getRootsMap();
        assertSame("Multiple invocations of getRootsMap() must return the same map instance",
                rootsFirst, rootsSecond);
    }
}
