package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getInterfaceType_3_SDTest {

    // A simple configuration mapping interface used for the test
    @ConfigMapping(prefix = "test")
    public interface TestConfig {
        String value();
    }

    @Test
    public void testGetInterfaceType() {
        // Retrieve the ConfigMapping annotation from the interface
        ConfigMapping configMapping = TestConfig.class.getAnnotation(ConfigMapping.class);
        // Obtain the ConfigMappingInterface representation for the TestConfig interface
        ConfigMappingInterface mappingInterface = ConfigMappingInterface.of(TestConfig.class, configMapping);
        // Verify that getInterfaceType() returns the original interface class
        assertEquals(TestConfig.class, mappingInterface.getInterfaceType());
    }
}
