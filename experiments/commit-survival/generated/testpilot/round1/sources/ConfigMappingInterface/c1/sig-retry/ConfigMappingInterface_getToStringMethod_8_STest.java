package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getToStringMethod_8_STest {

    // Interface with the default toStringMethod (i.e. not set)
    @ConfigMapping(prefix = "default")
    interface DefaultConfig {
        String value();
    }

    @Test
    public void testGetToStringMethodDefault() {
        // Obtain the ConfigMappingInterface representation for the default case
        ConfigMappingInterface defaultCmi = ConfigMappingInterface.from(DefaultConfig.class);

        // The default toStringMethod should be the enum constant named "DEFAULT"
        assertNotNull("toStringMethod should not be null", defaultCmi.getToStringMethod());
        assertEquals("DEFAULT", defaultCmi.getToStringMethod().name());
    }
}
