package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getInterfaceType_2_STest {

    // a simple dummy config mapping interface
    interface DummyConfig {
    }

    @Test
    public void testGetInterfaceType() throws Exception {
        // Create a mock that calls real methods
        ConfigMappingInterface mock = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);

        // Inject the expected interface type via reflection (the field name in the source is "interfaceType")
        Field interfaceTypeField = ConfigMappingInterface.class.getDeclaredField("interfaceType");
        interfaceTypeField.setAccessible(true);
        interfaceTypeField.set(mock, DummyConfig.class);

        // Verify that getInterfaceType returns the injected class
        Class<?> result = mock.getInterfaceType();
        assertNotNull("The returned interface type should not be null", result);
        assertEquals("The returned interface type should match the injected class",
                DummyConfig.class, result);
    }
}
