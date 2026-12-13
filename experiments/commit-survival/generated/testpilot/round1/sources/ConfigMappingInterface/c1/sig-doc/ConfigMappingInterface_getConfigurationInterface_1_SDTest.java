package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getConfigurationInterface_1_SDTest {

    // A simple configuration mapping interface – should be recognised.
    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();
    }

    // An interface that is *not* a configuration mapping – should return null.
    public interface NotConfig {
        String something();
    }

    @Test
    public void testGetConfigurationInterface() {
        // First call – should create and return a ConfigMappingInterface instance.
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        assertNotNull("ConfigMappingInterface should be returned for a @ConfigMapping interface", cmi);
        assertEquals("Interface class should be preserved", MyConfig.class, cmi.getInterfaceClass());
        assertEquals("Prefix should be read from the annotation", "my", cmi.getPrefix());

        // Naming strategy defaults to the one defined by the annotation (or the library default).
        NamingStrategy strategy = cmi.getNamingStrategy();
        assertNotNull("NamingStrategy should never be null", strategy);

        // Second call – the same cached instance must be returned.
        ConfigMappingInterface cached = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        assertSame("Subsequent calls must return the cached instance", cmi, cached);

        // A non‑config interface must yield null.
        ConfigMappingInterface notConfig = ConfigMappingInterface.getConfigurationInterface(NotConfig.class);
        assertNull("Non‑@ConfigMapping interfaces should return null", notConfig);
    }
}
