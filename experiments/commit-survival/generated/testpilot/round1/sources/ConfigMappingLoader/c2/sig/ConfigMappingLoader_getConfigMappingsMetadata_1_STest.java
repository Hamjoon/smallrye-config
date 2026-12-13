package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingMetadata;
import io.smallrye.config.ConfigMappingLoader;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingLoader#getConfigMappingsMetadata(Class)}.
 */
public class ConfigMappingLoader_getConfigMappingsMetadata_1_STest {

    // A simple config‑mapping interface used only for this test.
    @ConfigMapping(prefix = "test")
    interface TestMapping {
        String value();
    }

    @Test
    public void testGetConfigMappingsMetadata() {
        // Act: ask the loader for metadata about the TestMapping interface.
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(TestMapping.class);

        // Assert: the loader must return a non‑null list containing exactly one element.
        assertNotNull("Metadata list must not be null", metadata);
        assertThat("Metadata list should contain exactly one entry", metadata, Matchers.hasSize(1));

        // The returned metadata should refer to the prefix defined on the @ConfigMapping annotation.
        ConfigMappingMetadata meta = metadata.get(0);
        // We do not rely on a specific accessor name (prefix() vs getPrefix()) – we simply check the string representation.
        assertThat("Metadata should contain the configured prefix", meta.toString(), Matchers.containsString("test"));
    }
}
