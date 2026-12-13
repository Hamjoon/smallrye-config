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
        // Obtain the ConfigMappingInterface representation for the TestConfig interface
        ConfigMappingInterface mappingInterface = ConfigMappingInterface.of(TestConfig.class);

        // Verify that getInterfaceType() returns the original interface class
        assertEquals(TestConfig.class, mappingInterface.getInterfaceType());
    }
}
