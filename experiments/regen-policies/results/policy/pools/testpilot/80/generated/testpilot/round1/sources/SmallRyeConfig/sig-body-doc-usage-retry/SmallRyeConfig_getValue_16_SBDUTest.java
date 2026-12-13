package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.PropertiesConfigSource;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_16_SBDUTest {

    @Test
    public void testGetValue() {
        // Prepare an in‑memory config source with a single property
        Map<String, String> props = new HashMap<>();
        props.put("my.int", "42");
        PropertiesConfigSource source = new PropertiesConfigSource(props, "test-source", 100);

        // Build the SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Normal conversion – Integer
        Integer intValue = config.getValue("my.int", Converters.INTEGER_CONVERTER);
        assertEquals(Integer.valueOf(42), intValue);

        // 2. Direct ConfigValue conversion
        ConfigValue configValue = config.getValue("my.int", Converters.CONFIG_VALUE_CONVERTER);
        assertNotNull(configValue);
        assertEquals("42", configValue.getValue());
        assertEquals("my.int", configValue.getName());

        // 3. Optional conversion – Optional<Integer>
        // Use the built‑in getOptionalValue method instead of a non‑existent optionalConverter
        Optional<Integer> optionalInt = config.getOptionalValue("my.int", Integer.class);
        assertTrue(optionalInt.isPresent());
        assertEquals(Integer.valueOf(42), optionalInt.get());
    }
}
