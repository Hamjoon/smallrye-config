package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingMetadata;
import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class ConfigMappingLoader_getConfigMappingsMetadata_1_STest {

    // Simple config‑mapping interface used for the test
    @ConfigMapping(prefix = "test")
    interface TestMapping {
        // No methods needed – the loader only inspects the annotation on the type
    }

    @Test
    public void testGetConfigMappingsMetadata() {
        // Invoke the method under test
        List<ConfigMappingMetadata> metadataList = ConfigMappingLoader.getConfigMappingsMetadata(TestMapping.class);

        // Basic sanity checks
        assertNotNull("Metadata list must not be null", metadataList);
        assertEquals("Exactly one metadata entry should be returned", 1, metadataList.size());

        ConfigMappingMetadata metadata = metadataList.get(0);
        assertNotNull("Metadata entry must not be null", metadata);
        // Use the correct accessor methods defined in ConfigMappingMetadata
        assertEquals("Prefix must match the @ConfigMapping annotation", "test", metadata.prefix());

        // The name of the mapping defaults to the simple interface name
        assertEquals("Mapping name should be the simple interface name",
                TestMapping.class.getSimpleName(), metadata.name());
    }
}
