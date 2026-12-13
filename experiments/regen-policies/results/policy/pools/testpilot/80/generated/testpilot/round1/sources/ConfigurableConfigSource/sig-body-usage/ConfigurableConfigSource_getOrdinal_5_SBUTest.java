package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.OptionalInt;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ConfigurableConfigSource#getOrdinal()}.
 */
public class ConfigurableConfigSource_getOrdinal_5_SBUTest {

    @Test
    public void testGetOrdinal() {
        // -----------------------------------------------------------------
        // 1. When the underlying factory does NOT provide a priority the
        //    ConfigurableConfigSource must fall back to its default ordinal.
        // -----------------------------------------------------------------
        ConfigSourceFactory factoryWithoutPriority = Mockito.mock(ConfigSourceFactory.class);
        Mockito.when(factoryWithoutPriority.getPriority()).thenReturn(OptionalInt.empty());

        ConfigurableConfigSource sourceWithoutPriority = new ConfigurableConfigSource(factoryWithoutPriority);

        int expectedDefault = ConfigurableConfigSource.DEFAULT_ORDINAL;
        assertEquals("Ordinal should be the default when the factory has no priority",
                expectedDefault, sourceWithoutPriority.getOrdinal());

        // -----------------------------------------------------------------
        // 2. When the factory supplies a priority the source must return it.
        // -----------------------------------------------------------------
        ConfigSourceFactory factoryWithPriority = Mockito.mock(ConfigSourceFactory.class);
        int suppliedPriority = 275;
        Mockito.when(factoryWithPriority.getPriority()).thenReturn(OptionalInt.of(suppliedPriority));

        ConfigurableConfigSource sourceWithPriority = new ConfigurableConfigSource(factoryWithPriority);

        assertEquals("Ordinal should reflect the factory's supplied priority",
                suppliedPriority, sourceWithPriority.getOrdinal());
    }
}
