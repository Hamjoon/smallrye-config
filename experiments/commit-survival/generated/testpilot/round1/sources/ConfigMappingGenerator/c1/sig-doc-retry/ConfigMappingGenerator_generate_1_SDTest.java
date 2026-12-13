package io.smallrye.config;

import io.smallrye.config.ConfigMappingGenerator;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;

/**
 * Test for {@link ConfigMappingGenerator#generate(ConfigMappingInterface)}.
 */
public class ConfigMappingGenerator_generate_1_SDTest {

    // A minimal configuration interface used only for the purpose of the test.
    @ConfigMapping(prefix = "dummy")
    interface DummyConfig {
        // No properties – the generated implementation should still be produced.
    }

    @Test
    public void testGenerate() {
        // Mock a ConfigMappingInterface that describes the DummyConfig interface.
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class);

        // The current SmallRye Config API exposes the interface name rather than the Class object.
        Mockito.when(mapping.getInterfaceClassName()).thenReturn(DummyConfig.class.getName());

        // Naming strategy is required for the generator.
        Mockito.when(mapping.getNamingStrategy()).thenReturn(ConfigMapping.NamingStrategy.KEBAB_CASE);

        // The properties method returns an array, not a List.
        Mockito.when(mapping.getProperties())
               .thenReturn(new ConfigMappingInterface.Property[0]);

        // Invoke the generator.
        byte[] classBytes = ConfigMappingGenerator.generate(mapping);

        // Verify that a non‑null, non‑empty byte array is returned.
        assertNotNull("Generated class bytes must not be null", classBytes);
        assertThat("Generated class bytes must contain data", classBytes.length,
                Matchers.greaterThan(0));
    }
}
