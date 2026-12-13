package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingClass_getConfigurationClass_1_STest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        // dummy method to make it a valid config mapping interface
        String name();
    }

    // Simulate a generated implementation class that would normally be created by the
    // SmallRye Config processor. The implementation simply implements the interface.
    static class MyConfigImpl implements MyConfig {
        @Override
        public String name() {
            return "test";
        }
    }

    @Test
    public void testGetConfigurationClass() {
        // When the interface itself is supplied, the method should return the same class.
        Class<?> resultForInterface = ConfigMappingClass
                .getConfigurationClass(MyConfig.class)   // returns a ConfigMappingClass wrapper
                .getConfigurationClass();                // unwrap to the actual interface class
        assertEquals("The configuration class for the interface should be the interface itself",
                MyConfig.class, resultForInterface);

        // When a generated implementation (or any concrete class) is supplied,
        // the method should resolve back to the original configuration interface.
        Class<?> resultForImpl = ConfigMappingClass
                .getConfigurationClass(MyConfigImpl.class) // returns a ConfigMappingClass wrapper
                .getConfigurationClass();                // unwrap to the original interface class
        assertEquals("The configuration class for the implementation should resolve to the interface",
                MyConfig.class, resultForImpl);
    }
}
