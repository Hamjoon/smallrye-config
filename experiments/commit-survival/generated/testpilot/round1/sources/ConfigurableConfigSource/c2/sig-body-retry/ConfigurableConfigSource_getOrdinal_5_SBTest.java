package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;

import static org.junit.Assert.assertEquals;

public class ConfigurableConfigSource_getOrdinal_5_SBTest {

    @Test
    public void testGetOrdinal() throws Exception {
        // ---------- scenario 1 : factory provides a priority ----------
        ConfigSourceFactory factoryWithPriority = Mockito.mock(ConfigSourceFactory.class);
        Mockito.when(factoryWithPriority.getPriority()).thenReturn(OptionalInt.of(200));

        ConfigurableConfigSource source = new ConfigurableConfigSource(factoryWithPriority) {
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }
        };

        // verify that the ordinal comes from the factory
        assertEquals(200, source.getOrdinal());

        // ---------- scenario 2 : factory does NOT provide a priority ----------
        ConfigSourceFactory factoryWithoutPriority = Mockito.mock(ConfigSourceFactory.class);
        Mockito.when(factoryWithoutPriority.getPriority()).thenReturn(OptionalInt.empty());

        // replace the factory field with the new mock (the field is private)
        Field factoryField = ConfigurableConfigSource.class.getDeclaredField("factory");
        factoryField.setAccessible(true);
        factoryField.set(source, factoryWithoutPriority);

        // obtain the default ordinal value defined in ConfigurableConfigSource
        Field defaultOrdinalField = ConfigurableConfigSource.class.getDeclaredField("DEFAULT_ORDINAL");
        defaultOrdinalField.setAccessible(true);
        int defaultOrdinal = (int) defaultOrdinalField.getInt(null);

        // verify that the default ordinal is returned
        assertEquals(defaultOrdinal, source.getOrdinal());
    }
}
