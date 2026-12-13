package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getClassName()}.
 */
public class ConfigMappingInterface_getClassName_3_SDTest {

    // a dummy configuration mapping interface used only for the test
    interface DummyConfig {}

    @Test
    public void testGetClassName() {
        // mock the collaborators required by the constructor
        ConfigMapping configMapping = Mockito.mock(ConfigMapping.class);
        ConfigMapping.NamingStrategy namingStrategy = Mockito.mock(ConfigMapping.NamingStrategy.class);

        // create the ConfigMappingInterface instance under test
        ConfigMappingInterface cmi = new ConfigMappingInterface(configMapping, DummyConfig.class, namingStrategy);

        // expected format: <interface‑type‑name>_<hash‑code‑in‑hex>Impl
        String typeName = DummyConfig.class.getName();
        String expected = typeName + "_" + Integer.toHexString(typeName.hashCode()) + "Impl";

        // verify the result
        assertEquals("The generated class name does not match the expected format", expected, cmi.getClassName());
    }
}
