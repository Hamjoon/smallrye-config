package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingMetadata;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class ConfigMappingLoader_getConfigMappingsMetadata_1_STest {

    @Test
    public void testGetConfigMappingsMetadata() {
        // A simple config‑mapping interface
        @ConfigMapping(prefix = "test")
        interface TestMapping {
            String some();
        }

        // The loader should return a non‑empty list for a proper @ConfigMapping type
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(TestMapping.class);
        assertNotNull("Metadata list must not be null", metadata);
        assertEquals("Exactly one mapping metadata should be returned", 1, metadata.size());

        // Verify that the returned metadata refers to the correct type (using class name, as the API provides it)
        ConfigMappingMetadata first = metadata.get(0);
        assertEquals("The metadata type should match the mapping interface",
                TestMapping.class.getName(), first.getClassName());

        // A class without @ConfigMapping should yield an empty list
        class NotMapping {}
        List<ConfigMappingMetadata> empty = ConfigMappingLoader.getConfigMappingsMetadata(NotMapping.class);
        assertNotNull("Empty list must not be null", empty);
        assertTrue("No metadata should be returned for a non‑mapping class", empty.isEmpty());
    }
}
