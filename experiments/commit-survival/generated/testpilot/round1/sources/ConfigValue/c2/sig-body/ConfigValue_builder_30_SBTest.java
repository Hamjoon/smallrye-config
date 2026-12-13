package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConfigValue_builder_30_SBTest {

    @Test
    public void testBuilder() {
        // Arrange – create a mock ConfigSource
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        Mockito.when(mockSource.getName()).thenReturn("mockSource");
        Mockito.when(mockSource.getOrdinal()).thenReturn(200);

        // Act – build a ConfigValue using the builder API
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("rawValue")
                .withSourceName("sourceName")
                .withSourceOrdinal(300)
                .withConfigSource(mockSource)
                .build();

        // Assert – verify that all properties have been set correctly
        assertEquals("my.prop", configValue.getName());
        assertEquals("value", configValue.getValue());
        assertEquals("rawValue", configValue.getRawValue());
        assertEquals("sourceName", configValue.getSourceName());
        assertEquals(300, configValue.getSourceOrdinal());
        assertSame(mockSource, configValue.getConfigSource());
    }
}
