package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConfigValue_getSourceOrdinal_7_SBTest {

    @Test
    public void testGetSourceOrdinal() {
        // Arrange: create a mock ConfigValue and stub getConfigSourceOrdinal()
        ConfigValue mockConfigValue = Mockito.mock(ConfigValue.class);
        int expectedOrdinal = 456;
        Mockito.when(mockConfigValue.getConfigSourceOrdinal()).thenReturn(expectedOrdinal);

        // Act: invoke the default method getSourceOrdinal()
        int actualOrdinal = mockConfigValue.getSourceOrdinal();

        // Assert: the returned ordinal matches the stubbed value
        assertEquals("getSourceOrdinal should return the value from getConfigSourceOrdinal",
                     expectedOrdinal, actualOrdinal);

        // Verify that getConfigSourceOrdinal was indeed called
        Mockito.verify(mockConfigValue).getConfigSourceOrdinal();
    }
}
