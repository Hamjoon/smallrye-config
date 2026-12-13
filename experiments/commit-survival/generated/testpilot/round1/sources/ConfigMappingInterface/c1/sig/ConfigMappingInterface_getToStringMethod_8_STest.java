package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.ToStringMethod;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getToStringMethod_8_STest {

    // Interface with the default toStringMethod (i.e. not set)
    @ConfigMapping(prefix = "default")
    interface DefaultConfig {
        String value();
    }

    // Interface with an explicit toStringMethod = NONE
    @ConfigMapping(prefix = "none", toStringMethod = ConfigMapping.ToStringMethod.NONE)
    interface NoneConfig {
        String value();
    }

    @Test
    public void testGetToStringMethod() {
        // Obtain the ConfigMappingInterface representation for the default case
        ConfigMappingInterface defaultCmi = ConfigMappingInterface.from(DefaultConfig.class);
        // The default value defined in the @ConfigMapping annotation is DEFAULT
        assertEquals("Expected DEFAULT toStringMethod when not explicitly set",
                ToStringMethod.DEFAULT, defaultCmi.getToStringMethod());

        // Obtain the ConfigMappingInterface representation for the explicit NONE case
        ConfigMappingInterface noneCmi = ConfigMappingInterface.from(NoneConfig.class);
        // The explicit value set in the annotation should be returned
        assertEquals("Expected NONE toStringMethod when explicitly set",
                ToStringMethod.NONE, noneCmi.getToStringMethod());
    }
}
