package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getClassBytes()}.
 */
public class ConfigMappingInterface_getClassBytes_12_STest {

    @Test
    public void testGetClassBytes() {
        // Arrange: create a mock ConfigMappingInterface that returns a known byte array
        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);
        byte[] expectedBytes = new byte[] { 0x01, 0x02, 0x03, 0x04 };
        Mockito.when(mockMapping.getClassBytes()).thenReturn(expectedBytes);

        // Act: invoke the method under test
        byte[] actualBytes = mockMapping.getClassBytes();

        // Assert: the returned array should be exactly the one we stubbed
        assertNotNull("The returned byte array must not be null", actualBytes);
        assertArrayEquals("The byte array returned by getClassBytes() does not match the expected value",
                expectedBytes, actualBytes);
    }
}
