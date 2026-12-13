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

    // a minimal dummy config‑mapping interface used only for stubbing
    interface TestConfig {}

    @Test
    public void testGenerate() {
        // Create a minimal mock of ConfigMappingInterface
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class);

        // Stub the methods that the generator is expected to call.
        // ConfigMappingInterface does not expose a getInterfaceName() method;
        // instead it provides getInterfaceClass().
        Mockito.when(mapping.getInterfaceClass()).thenReturn(TestConfig.class);
        Mockito.when(mapping.getNamingStrategy())
               .thenReturn(ConfigMapping.NamingStrategy.KEBAB_CASE);
        // getProperties() returns an array, not a List
        Mockito.when(mapping.getProperties()).thenReturn(new ConfigMapping.Property[0]);

        // Invoke the generator
        byte[] classBytes = ConfigMappingGenerator.generate(mapping);

        // Basic sanity checks – the generator must return a non‑null byte array
        // that contains at least one byte (the class file header).
        assertNotNull("Generated class bytes should not be null", classBytes);
        assertTrue("Generated class bytes should contain data", classBytes.length > 0);
    }
}
