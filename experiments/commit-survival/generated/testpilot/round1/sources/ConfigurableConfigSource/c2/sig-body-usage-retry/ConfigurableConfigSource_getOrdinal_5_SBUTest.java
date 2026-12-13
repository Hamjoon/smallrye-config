package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import java.util.OptionalInt;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConfigurableConfigSource_getOrdinal_5_SBUTest {

    @Test
    public void testGetOrdinal() {
        // Arrange: mock a ConfigSourceFactory that reports a specific priority
        ConfigSourceFactory mockFactory = Mockito.mock(ConfigSourceFactory.class);
        Mockito.when(mockFactory.getPriority()).thenReturn(OptionalInt.of(275));

        // Act: create the ConfigurableConfigSource with the mocked factory
        ConfigurableConfigSource source = new ConfigurableConfigSource(mockFactory);

        // Assert: the ordinal reported by the source matches the factory's priority
        assertEquals(275, source.getOrdinal());
    }
}
