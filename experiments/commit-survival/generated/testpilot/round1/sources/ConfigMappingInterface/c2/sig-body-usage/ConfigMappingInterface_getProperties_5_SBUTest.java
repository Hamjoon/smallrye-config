package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getProperties_5_SBUTest {

    @Test
    public void testGetProperties() {
        // Create a mock of ConfigMappingInterface that calls real default methods
        ConfigMappingInterface configMapping = Mockito.mock(ConfigMappingInterface.class,
                Mockito.CALLS_REAL_METHODS);

        // Prepare a dummy Property array that will be returned by the abstract getProperties()
        Property dummyProperty = Mockito.mock(Property.class);
        Property[] expected = new Property[] { dummyProperty };

        // Stub the abstract getProperties() method to return our dummy array
        Mockito.when(configMapping.getProperties()).thenReturn(expected);

        // Invoke the method under test with includeSuper = false
        Property[] actual = configMapping.getProperties(false);

        // Verify that the returned array is exactly the one supplied by the stub
        assertSame("When includeSuper is false the method should delegate to getProperties()", 
                expected, actual);
    }
}
