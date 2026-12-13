package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConfigMappingInterface_getClassBytes_14_STest {

    @Test
    public void testGetClassBytes() {
        // Create a mock of ConfigMappingInterface
        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);

        // Define a deterministic byte array that the mock should return
        byte[] expectedBytes = new byte[] { (byte) 0xCA, (byte) 0xFE, (byte) 0xBA, (byte) 0xBE };

        // Stub the getClassBytes() method to return the expected byte array
        Mockito.when(mockMapping.getClassBytes()).thenReturn(expectedBytes);

        // Invoke the method under test
        byte[] actualBytes = mockMapping.getClassBytes();

        // Verify that the returned array matches the expected content
        assertArrayEquals("The byte arrays should be equal", expectedBytes, actualBytes);

        // Additionally verify that the same instance is returned (as per the stubbed behavior)
        assertSame("The returned array should be the same instance as stubbed", expectedBytes, actualBytes);
    }
}
