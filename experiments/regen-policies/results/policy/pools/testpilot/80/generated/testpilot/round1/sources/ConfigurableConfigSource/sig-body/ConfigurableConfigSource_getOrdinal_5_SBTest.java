package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.OptionalInt;

import static org.junit.Assert.*;

public class ConfigurableConfigSource_getOrdinal_5_SBTest {

    @Test
    public void testGetOrdinal() throws Exception {
        // ----- scenario 1: factory provides a priority -----
        ConfigSourceFactory factoryWithPriority = Mockito.mock(ConfigSourceFactory.class);
        Mockito.when(factoryWithPriority.getPriority()).thenReturn(OptionalInt.of(200));

        ConfigurableConfigSource sourceWithPriority = Mockito.mock(ConfigurableConfigSource.class, Mockito.CALLS_REAL_METHODS);
        Field factoryField = ConfigurableConfigSource.class.getDeclaredField("factory");
        factoryField.setAccessible(true);
        factoryField.set(sourceWithPriority, factoryWithPriority);

        int ordinalFromPriority = sourceWithPriority.getOrdinal();
        assertEquals("Ordinal should be the value supplied by the factory", 200, ordinalFromPriority);

        // ----- scenario 2: factory does NOT provide a priority (uses default) -----
        ConfigSourceFactory factoryWithoutPriority = Mockito.mock(ConfigSourceFactory.class);
        Mockito.when(factoryWithoutPriority.getPriority()).thenReturn(OptionalInt.empty());

        ConfigurableConfigSource sourceWithoutPriority = Mockito.mock(ConfigurableConfigSource.class, Mockito.CALLS_REAL_METHODS);
        factoryField.set(sourceWithoutPriority, factoryWithoutPriority);

        // obtain the default ordinal defined in ConfigurableConfigSource
        Field defaultOrdinalField = ConfigurableConfigSource.class.getDeclaredField("DEFAULT_ORDINAL");
        defaultOrdinalField.setAccessible(true);
        int defaultOrdinal = (int) defaultOrdinalField.get(null);

        int ordinalFromDefault = sourceWithoutPriority.getOrdinal();
        assertEquals("Ordinal should fall back to the default when factory priority is absent",
                defaultOrdinal, ordinalFromDefault);
    }
}
