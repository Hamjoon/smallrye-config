package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_16_SBDTest {

    @Test
    public void testGetValue() {
        // Create a simple ConfigSource that supplies a single property
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.int", "42");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "TestSource";
            }

            @Override
            public int getOrdinal() {
                // low ordinal to make sure it is picked up
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDefaultInterceptors()
                .withSources(source)
                .build();

        // 1. Normal conversion to Integer
        int intValue = config.getValue("my.int", Converters.toInteger());
        assertEquals(42, intValue);

        // 2. Conversion to String (no conversion really)
        String stringValue = config.getValue("my.int", Converters.toString());
        assertEquals("42", stringValue);

        // 3. Retrieve the raw ConfigValue using the special CONFIG_VALUE_CONVERTER
        ConfigValue configValue = config.getValue("my.int", Converters.CONFIG_VALUE_CONVERTER);
        assertNotNull(configValue);
        assertEquals("my.int", configValue.getName());
        assertEquals("42", configValue.getValue());

        // 4. Optional conversion – should return Optional.of(42)
        Optional<Integer> optionalInt = config.getValue("my.int",
                Converters.optionalConverter(Converters.toInteger()));
        assertTrue(optionalInt.isPresent());
        assertEquals(Integer.valueOf(42), optionalInt.get());
    }
}
