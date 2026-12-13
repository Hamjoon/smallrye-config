package io.smallrye.config;

import io.smallrye.config.ConfigMappingGenerator;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.ToStringMethod;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingGenerator#generate(ConfigMappingInterface)}.
 */
public class ConfigMappingGenerator_generate_1_SBDTest {

    @Test
    public void testGenerate() {
        // ----- Arrange -------------------------------------------------------
        // Mock the ConfigMappingInterface that the generator expects.
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class);

        // Minimal data required by the generator.
        String internalName = "io/smallrye/config/GeneratedConfig";
        Mockito.when(mapping.getClassInternalName()).thenReturn(internalName);
        // Use any class as the interface type – the generator only needs its Class object.
        // The cast is required because the generic return type of getInterfaceType() is
        // Class<?>, and Mockito needs an explicit type to match.
        Mockito.when(mapping.getInterfaceType()).thenReturn((Class<?>) ConfigMappingGenerator_generate_1_SBDTest.class);
        // Naming strategy handling.
        Mockito.when(mapping.hasNamingStrategy()).thenReturn(true);
        Mockito.when(mapping.getNamingStrategy()).thenReturn(ConfigMapping.NamingStrategy.KEBAB_CASE);
        // toString method – we disable generation to keep the test simple.
        ToStringMethod toStringMethod = Mockito.mock(ToStringMethod.class);
        Mockito.when(toStringMethod.generate()).thenReturn(false);
        Mockito.when(mapping.getToStringMethod()).thenReturn(toStringMethod);

        // ----- Act -----------------------------------------------------------
        byte[] classBytes = ConfigMappingGenerator.generate(mapping);

        // ----- Assert ---------------------------------------------------------
        // The generator must return a non‑null, non‑empty byte array.
        assertThat(classBytes, Matchers.notNullValue());
        assertTrue("Generated class bytecode should not be empty", classBytes.length > 0);

        // The internal name should appear somewhere in the constant pool of the class file.
        // A simple string search is sufficient for this test (it may appear as UTF‑8 bytes).
        String classContent = new String(classBytes);
        assertThat(classContent, Matchers.containsString(internalName));

        // Verify that the generator consulted the expected parts of the mapping.
        Mockito.verify(mapping).getClassInternalName();
        Mockito.verify(mapping).getInterfaceType();
        Mockito.verify(mapping).hasNamingStrategy();
        Mockito.verify(mapping).getNamingStrategy();
        Mockito.verify(mapping).getToStringMethod();
        Mockito.verify(toStringMethod).generate();
    }
}
