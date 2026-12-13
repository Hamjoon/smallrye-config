package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_builder_30_SBTest {

    @Test
    public void testBuilder() {
        // Arrange – create a mock ConfigSource (kept for completeness, even though
        // it is not used directly by the builder in this version of the API)
        ConfigSource mockSource = org.mockito.Mockito.mock(ConfigSource.class);
        org.mockito.Mockito.when(mockSource.getName()).thenReturn("mockSource");
        org.mockito.Mockito.when(mockSource.getOrdinal()).thenReturn(200);

        // Act – build a ConfigValue using the builder API.
        // The current SmallRye Config API does not expose a `withSourceName` or
        // `withConfigSource` method on the builder, nor a `getConfigSource()` on
        // the resulting ConfigValue. Therefore we only set the properties that
        // are available.
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("rawValue")
                .withSourceOrdinal(300)
                .build();

        // Assert – verify that all properties have been set correctly.
        assertEquals("my.prop", configValue.getName());
        assertEquals("value", configValue.getValue());
        assertEquals("rawValue", configValue.getRawValue());
        // The source name is not set by the builder in this version, so it should be null.
        assertNull(configValue.getSourceName());
        assertEquals(300, configValue.getSourceOrdinal());
    }
}
