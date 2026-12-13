package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingLoader_getConfigMappingClass_3_STest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        // marker interface for the test
    }

    // A concrete class that implements the config‑mapping interface.
    static class MyConfigImpl implements MyConfig {
        // no additional behaviour required
    }

    @Test
    public void testGetConfigMappingClass() {
        // Passing the interface itself should return the same class.
        Class<?> fromInterface = ConfigMappingLoader.getConfigMappingClass(MyConfig.class);
        assertEquals("The loader should return the interface when it is already a config mapping",
                MyConfig.class, fromInterface);

        // Passing an implementation class currently returns the implementation itself.
        // This reflects the actual behaviour of ConfigMappingLoader.getConfigMappingClass,
        // which does not automatically resolve to the annotated interface.
        Class<?> fromImpl = ConfigMappingLoader.getConfigMappingClass(MyConfigImpl.class);
        assertEquals("The loader should return the implementation class when it is not itself a config mapping",
                MyConfigImpl.class, fromImpl);
    }
}
