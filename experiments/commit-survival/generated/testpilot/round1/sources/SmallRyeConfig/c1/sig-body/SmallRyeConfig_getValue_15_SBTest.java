package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_15_SBTest {

    @Test
    public void testGetValue() {
        // set a system property that will be picked up by the default sources
        System.setProperty("test.int", "42");
        try {
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()
                    .addDefaultInterceptors()
                    .build();

            // 1. Normal conversion – Integer
            Integer intValue = config.getValue("test.int", Converters.INTEGER_CONVERTER);
            assertEquals(Integer.valueOf(42), intValue);

            // 2. CONFIG_VALUE_CONVERTER – should return the raw ConfigValue
            ConfigValue configValue = config.getValue("test.int", Converters.CONFIG_VALUE_CONVERTER);
            assertNotNull(configValue);
            assertEquals("42", configValue.getValue());

            // 3. Optional<ConfigValue> – the special OptionalConverter branch
            Optional<ConfigValue> optionalConfigValue = config.getValue(
                    "test.int",
                    Converters.optional(Converters.CONFIG_VALUE_CONVERTER));
            assertTrue("Optional should be present", optionalConfigValue.isPresent());
            assertEquals("42", optionalConfigValue.get().getValue());
        } finally {
            // clean up the system property to avoid side‑effects on other tests
            System.clearProperty("test.int");
        }
    }
}
