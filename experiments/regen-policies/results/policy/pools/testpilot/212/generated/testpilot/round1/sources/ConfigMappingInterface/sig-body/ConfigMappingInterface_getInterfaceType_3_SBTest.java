package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getInterfaceType_3_SBTest {

    // a simple dummy config mapping interface used only for the test
    interface DummyConfig {
        // no methods needed
    }

    @Test
    public void testGetInterfaceType() {
        // arrange – create a ConfigMappingInterface instance with a known interface type
        ConfigMappingInterface cmi = new ConfigMappingInterface(
                DummyConfig.class,                     // the interface type we want to retrieve
                NamingStrategy.KEBAB_CASE,            // any naming strategy (the value is irrelevant for this test)
                "dummy.prefix",                       // a dummy prefix
                null,                                 // parent – not needed for this test
                null,                                 // root – not needed for this test
                null                                  // configMapping – not needed for this test
        );

        // act – invoke the method under test
        Class<?> result = cmi.getInterfaceType();

        // assert – the returned class must be exactly the one we supplied
        assertSame("getInterfaceType should return the exact interface class supplied to the constructor",
                DummyConfig.class, result);
    }
}
