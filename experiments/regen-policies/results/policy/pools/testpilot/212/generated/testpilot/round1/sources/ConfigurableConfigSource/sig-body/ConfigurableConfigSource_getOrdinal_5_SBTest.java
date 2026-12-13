package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.OptionalInt;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigurableConfigSource#getOrdinal()}.
 */
public class ConfigurableConfigSource_getOrdinal_5_SBTest {

    @Test
    public void testGetOrdinal() throws Exception {
        // Arrange: mock a ConfigSourceFactory that returns a specific priority
        ConfigSourceFactory mockFactory = Mockito.mock(ConfigSourceFactory.class);
        Mockito.when(mockFactory.getPriority()).thenReturn(OptionalInt.of(200));

        // Create a mock of ConfigurableConfigSource that calls real methods
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class, Mockito.CALLS_REAL_METHODS);

        // Inject the mocked factory into the ConfigurableConfigSource instance via reflection
        Field factoryField = ConfigurableConfigSource.class.getDeclaredField("factory");
        factoryField.setAccessible(true);
        factoryField.set(source, mockFactory);

        // Act: invoke the method under test
        int ordinal = source.getOrdinal();

        // Assert: the ordinal should be the value supplied by the mocked factory
        assertEquals(200, ordinal);
    }
}
