package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigValue#from(String, String)} and the resulting {@link ConfigValue.ConfigValueBuilder}.
 */
public class ConfigValue_from_29_STest {

    @Test
    public void testFrom() {
        // ----- Build a ConfigValue with all optional attributes set -----
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        Mockito.when(mockSource.getName()).thenReturn("mySource");

        ConfigValue full = ConfigValue.from("my.prop", "123")
                .withRawValue("raw123")
                .withSourceName("mySource")
                .withSourceOrdinal(200)
                .withConfigSource(mockSource)
                .withProfile("dev")
                .build();

        assertEquals("my.prop", full.getName());
        assertEquals("123", full.getValue());
        assertEquals("raw123", full.getRawValue());
        assertEquals("mySource", full.getSourceName());
        assertEquals(200, full.getSourceOrdinal());
        assertSame(mockSource, full.getConfigSource());
        assertEquals("dev", full.getProfile());

        // ----- Build a ConfigValue using only the mandatory fields -----
        ConfigValue minimal = ConfigValue.from("simple.key", "simpleValue").build();

        assertEquals("simple.key", minimal.getName());
        assertEquals("simpleValue", minimal.getValue());
        // When raw value is not supplied it defaults to the value
        assertEquals("simpleValue", minimal.getRawValue());
        // Optional fields should be their defaults (null / 0)
        assertNull(minimal.getSourceName());
        assertEquals(0, minimal.getSourceOrdinal());
        assertNull(minimal.getConfigSource());
        assertNull(minimal.getProfile());
    }
}
