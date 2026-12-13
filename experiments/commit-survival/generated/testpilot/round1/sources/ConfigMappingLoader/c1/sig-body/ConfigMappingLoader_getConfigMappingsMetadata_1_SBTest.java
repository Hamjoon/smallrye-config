package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingMetadata;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class ConfigMappingLoader_getConfigMappingsMetadata_1_SBTest {

    @Test
    public void testGetConfigMappingsMetadata() {
        // Use a type that is definitely not a config‑mapping (java.lang.String)
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(String.class);

        // The loader should never return null and, for a non‑mapping type, the list must be empty
        assertNotNull("Resulting metadata list must not be null", metadata);
        assertTrue("Metadata list should be empty for a non‑config‑mapping type", metadata.isEmpty());
    }
}
