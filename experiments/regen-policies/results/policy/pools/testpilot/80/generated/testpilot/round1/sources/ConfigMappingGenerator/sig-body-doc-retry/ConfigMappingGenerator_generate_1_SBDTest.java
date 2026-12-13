package io.smallrye.config;

import io.smallrye.config.ConfigMappingGenerator;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.Property;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.List;

/**
 * Minimal test for {@link ConfigMappingGenerator#generate(ConfigMappingInterface)}.
 * It verifies that a byte array is produced for a simple, empty configuration mapping.
 */
public class ConfigMappingGenerator_generate_1_SBDTest {

    // A dummy configuration interface – the content is irrelevant for this test.
    @ConfigMapping
    interface TestConfig {
    }

    @Test
    public void testGenerate() {
        // Create a mock ConfigMappingInterface that represents the mapping of TestConfig
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class);

        // Stub the required methods used by ConfigMappingGenerator.generate(...)
        Mockito.when(mapping.getClassInternalName())
                .thenReturn("io/smallrye/config/TestConfig"); // internal name used by ASM

        // getInterfaceType returns a Class<?>, so we need an unchecked cast here
        Mockito.when(mapping.getInterfaceType())
                .thenReturn((Class<?>) TestConfig.class);

        Mockito.when(mapping.hasNamingStrategy())
                .thenReturn(false);
        // getNamingStrategy will not be called when hasNamingStrategy() returns false,
        // but we stub it anyway to avoid accidental NPEs.
        Mockito.when(mapping.getNamingStrategy())
                .thenReturn(null);

        // No properties – an empty configuration mapping.
        // getProperties() returns List<Property>, so we cast the empty list accordingly.
        @SuppressWarnings("unchecked")
        List<Property> emptyProperties = (List<Property>) Collections.emptyList();
        Mockito.when(mapping.getProperties())
                .thenReturn(emptyProperties);

        // Invoke the generator
        byte[] classBytes = ConfigMappingGenerator.generate(mapping);

        // Basic sanity checks
        assertNotNull("Generated class bytes should not be null", classBytes);
        assertTrue("Generated class bytes should have positive length", classBytes.length > 0);

        // Optional: verify that the generated class contains the expected internal name.
        // The class file stores UTF‑8 constants; a simple string search is sufficient.
        String classContent = new String(classBytes);
        assertTrue("Generated class should contain the internal name of the interface",
                classContent.contains("io/smallrye/config/TestConfig"));
    }
}
