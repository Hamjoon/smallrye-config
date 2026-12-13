package io.smallrye.config;

import io.smallrye.config.ConfigMappingGenerator;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Collections;

/**
 * Tests for {@link ConfigMappingGenerator#generate(ConfigMappingInterface)}.
 */
public class ConfigMappingGenerator_generate_1_SDTest {

    @Test
    public void testGenerate() {
        // Create a minimal mock of ConfigMappingInterface
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class);

        // Stub the methods that the generator is expected to call.
        // The exact method names are based on the public API of ConfigMappingInterface.
        Mockito.when(mapping.getInterfaceName()).thenReturn("TestConfig");
        Mockito.when(mapping.getNamingStrategy())
               .thenReturn(ConfigMapping.NamingStrategy.KEBAB_CASE);
        Mockito.when(mapping.getProperties()).thenReturn(Collections.emptyList());

        // Invoke the generator
        byte[] classBytes = ConfigMappingGenerator.generate(mapping);

        // Basic sanity checks – the generator must return a non‑null byte array
        // that contains at least one byte (the class file header).
        assertNotNull("Generated class bytes should not be null", classBytes);
        assertTrue("Generated class bytes should contain data", classBytes.length > 0);
    }
}
