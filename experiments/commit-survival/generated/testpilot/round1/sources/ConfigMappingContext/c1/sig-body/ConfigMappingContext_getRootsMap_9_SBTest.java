package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingContext#getRootsMap()}.
 */
public class ConfigMappingContext_getRootsMap_9_SBTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testGetRootsMap() {
        // Create a mock ConfigMapping – the concrete value is irrelevant for this test.
        ConfigMapping mockMapping = Mockito.mock(ConfigMapping.class);

        // Initialise the context.  The public constructor that accepts a ConfigMapping
        // (or an array of them) is the one used by the library; passing the mock is enough.
        ConfigMappingContext context = new ConfigMappingContext(mockMapping);

        // The roots map must never be null.
        java.util.Map<Class<?>, java.util.Map<String, Object>> rootsFirst = context.getRootsMap();
        assertNotNull("The roots map returned by getRootsMap() must not be null", rootsFirst);

        // When a context is freshly created it contains no root entries.
        assertTrue("A newly created ConfigMappingContext should have an empty roots map",
                rootsFirst.isEmpty());

        // Subsequent calls must return the exact same map instance (the method is a simple getter).
        java.util.Map<Class<?>, java.util.Map<String, Object>> rootsSecond = context.getRootsMap();
        assertSame("Multiple invocations of getRootsMap() must return the same map instance",
                rootsFirst, rootsSecond);
    }
}
