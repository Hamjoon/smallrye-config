package io.smallrye.config;

import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getInterfaceType_3_SBTest {

    // a simple dummy config mapping interface used only for the test
    interface DummyConfig {
        // no methods needed
    }

    @Test
    public void testGetInterfaceType() {
        // The constructor of ConfigMappingInterface expects:
        //   1) the interface class,
        //   2) an array of child ConfigMappingInterface objects (can be empty),
        //   3) an array of Property objects (can be empty).
        // For this test we only care about the interface class, so we pass empty arrays.
        ConfigMappingInterface cmi = new ConfigMappingInterface(
                DummyConfig.class,
                new ConfigMappingInterface[0],
                new ConfigMappingInterface.Property[0]
        );

        // act – invoke the method under test
        Class<?> result = cmi.getInterfaceType();

        // assert – the returned class must be exactly the one we supplied
        assertSame(
                "getInterfaceType should return the exact interface class supplied to the constructor",
                DummyConfig.class,
                result
        );
    }
}
