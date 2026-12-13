package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.PropertiesConfigSource;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_18_SBDUTest {

    @Test
    public void testGetValue() {
        // Build a SmallRyeConfig with a few known properties
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSource(
                        Map.of(
                                "app.port", "8080",
                                "app.enabled", "true",
                                "app.name", "SmallRye"
                        ),
                        "test-source",
                        100))
                .build();

        // 1. Retrieve an Integer using the built‑in INTEGER converter
        Integer port = config.getValue("app.port", Converters.INTEGER);
        assertEquals(Integer.valueOf(8080), port);

        // 2. Retrieve a Boolean using the built‑in BOOLEAN converter
        Boolean enabled = config.getValue("app.enabled", Converters.BOOLEAN);
        assertEquals(Boolean.TRUE, enabled);

        // 3. Retrieve a raw ConfigValue using the special CONFIG_VALUE_CONVERTER
        ConfigValue nameValue = config.getValue("app.name", Converters.CONFIG_VALUE_CONVERTER);
        assertNotNull(nameValue);
        assertEquals("app.name", nameValue.getName());
        assertEquals("SmallRye", nameValue.getValue());
        // The ConfigValue should report no conversion problems
        assertTrue(nameValue.getProblems().isEmpty());

        // 4. Verify that a missing property returns the default behaviour (null for non‑optional converters)
        // The SmallRyeConfig#getValue contract throws NoSuchElementException for missing keys,
        // but we can test that the ConfigValue converter returns a ConfigValue with a null value.
        ConfigValue missing = config.getValue("non.existent", Converters.CONFIG_VALUE_CONVERTER);
        assertNotNull(missing);
        assertNull(missing.getValue());
    }
}
