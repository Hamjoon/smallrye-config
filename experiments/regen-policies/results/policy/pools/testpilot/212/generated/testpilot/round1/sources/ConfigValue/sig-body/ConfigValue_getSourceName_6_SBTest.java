package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConfigValue_getSourceName_6_SBTest {

    @Test
    public void testGetSourceName() {
        // Arrange: create a mock ConfigValue and stub the underlying source name
        ConfigValue configValue = Mockito.mock(ConfigValue.class);
        Mockito.when(configValue.getConfigSourceName()).thenReturn("my-config-source");

        // Act: invoke the default method getSourceName()
        String sourceName = configValue.getSourceName();

        // Assert: the returned value must be the same as the stubbed config source name
        assertEquals("my-config-source", sourceName);
    }
}
