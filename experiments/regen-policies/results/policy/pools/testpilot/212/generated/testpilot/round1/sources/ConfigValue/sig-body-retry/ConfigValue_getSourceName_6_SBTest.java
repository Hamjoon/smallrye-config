package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConfigValue_getSourceName_6_SBTest {

    @Test
    public void testGetSourceName() {
        // Arrange: create a mock ConfigValue that calls real (default) methods
        ConfigValue configValue = Mockito.mock(ConfigValue.class, Mockito.CALLS_REAL_METHODS);
        Mockito.when(configValue.getConfigSourceName()).thenReturn("my-config-source");

        // Act: invoke the default method getSourceName()
        String sourceName = configValue.getSourceName();

        // Assert: the returned value must be the same as the stubbed config source name
        assertEquals("my-config-source", sourceName);
    }
}
