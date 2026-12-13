package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConfigValue_getSourceOrdinal_7_SBTest {

    @Test
    public void testGetSourceOrdinal() {
        // Create a mock ConfigValue that calls real default methods
        ConfigValue configValue = Mockito.mock(ConfigValue.class, Mockito.CALLS_REAL_METHODS);
        // Stub the underlying getConfigSourceOrdinal() to return a known value
        Mockito.when(configValue.getConfigSourceOrdinal()).thenReturn(123);

        // Verify that getSourceOrdinal() delegates to getConfigSourceOrdinal()
        assertEquals("getSourceOrdinal should return the same value as getConfigSourceOrdinal",
                     123, configValue.getSourceOrdinal());
    }
}
