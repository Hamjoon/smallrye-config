package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_15_SBDTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // Build a SmallRyeConfig with a single property "my.prop" = "123"
        // -----------------------------------------------------------------
        Map<String, String> props = Collections.singletonMap("my.prop", "123");
        ConfigSource testSource = new ConfigSource() {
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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // ---------------------------------------------------------------
        // 1. Normal conversion – String to Integer
        // ---------------------------------------------------------------
        Integer intValue = config.getValue("my.prop", Converters.INTEGER);
        assertEquals(Integer.valueOf(123), intValue);

        // ---------------------------------------------------------------
        // 2. Optional conversion – should return Optional.of(Integer)
        // ---------------------------------------------------------------
        Optional<Integer> optionalInt = config.getValue("my.prop", Converters.optional(Converters.INTEGER));
        assertTrue("Optional value should be present", optionalInt.isPresent());
        assertEquals(Integer.valueOf(123), optionalInt.get());

        // ---------------------------------------------------------------
        // 3. ConfigValue conversion – special case handled inside getValue
        // ---------------------------------------------------------------
        ConfigValue configValue = config.getValue("my.prop", Converters.CONFIG_VALUE_CONVERTER);
        assertNotNull("ConfigValue must not be null", configValue);
        assertEquals("my.prop", configValue.getName());
        assertEquals("123", configValue.getValue());

        // ---------------------------------------------------------------
        // 4. Missing property – getValue should throw NoSuchElementException
        // ---------------------------------------------------------------
        try {
            config.getValue("missing.prop", Converters.STRING);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }
}
