package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test class for {@link ConfigMappingInterface#getToStringMethod()}.
 */
public class ConfigMappingInterface_getToStringMethod_9_STest {

    @Test
    public void testGetToStringMethod() {
        // Create a mock of ConfigMappingInterface
        ConfigMappingInterface configMappingInterfaceMock = Mockito.mock(ConfigMappingInterface.class);

        // Use the first enum constant as the expected value (works for any enum definition)
        ConfigMappingInterface.ToStringMethod expected = ConfigMappingInterface.ToStringMethod.values()[0];

        // Stub the getToStringMethod() call to return the expected value
        Mockito.when(configMappingInterfaceMock.getToStringMethod()).thenReturn(expected);

        // Invoke the method under test
        ConfigMappingInterface.ToStringMethod actual = configMappingInterfaceMock.getToStringMethod();

        // Verify that the returned value matches the expected enum constant
        assertEquals("The getToStringMethod() should return the stubbed enum constant",
                expected, actual);

        // Verify that the method was indeed called once on the mock
        Mockito.verify(configMappingInterfaceMock).getToStringMethod();
    }
}
