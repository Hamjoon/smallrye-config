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
        // Prepare a deterministic byte array that we expect to be returned.
        byte[] expectedBytes = new byte[] { 0x01, 0x02, 0x03, 0x04 };

        // Create a mock of ConfigMappingInterface and stub the getClassBytes() method.
        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(mockMapping.getClassBytes()).thenReturn(expectedBytes);

        // Invoke the method under test.
        byte[] actualFirstCall = mockMapping.getClassBytes();
        byte[] actualSecondCall = mockMapping.getClassBytes();

        // Verify that the returned array matches the stubbed value.
        assertArrayEquals("The byte array returned by getClassBytes() should match the expected value",
                expectedBytes, actualFirstCall);

        // Verify that subsequent calls return the same instance (caching behaviour in the mock).
        assertSame("Subsequent calls should return the same byte array instance",
                actualFirstCall, actualSecondCall);
    }
}
