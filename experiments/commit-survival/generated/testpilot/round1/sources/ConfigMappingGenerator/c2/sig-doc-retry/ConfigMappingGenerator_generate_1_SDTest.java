package io.smallrye.config;

import io.smallrye.config.ConfigMappingGenerator;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingGenerator#generate(ConfigMappingInterface)}.
 */
public class ConfigMappingGenerator_generate_1_SDTest {

    @Test
    public void testGenerate() {
        // Mock a minimal ConfigMappingInterface – name, naming strategy and an empty property list.
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(mapping.name()).thenReturn("test-mapping");
        Mockito.when(mapping.namingStrategy()).thenReturn(ConfigMapping.NamingStrategy.KEBAB_CASE);
        Mockito.when(mapping.properties()).thenReturn(new ConfigMappingInterface.Property[0]);

        // Invoke the generator.
        byte[] classBytes = ConfigMappingGenerator.generate(mapping);

        // Verify that a non‑null, non‑empty byte array is produced.
        assertNotNull("Generated class bytes should not be null", classBytes);
        assertTrue("Generated class bytes should contain data", classBytes.length > 0);
    }
}
