package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class SmallRyeConfig_convertValue_17_SDTest {

    @Test
    public void testConvertValue() {
        // Build a minimal config instance – we only need the convertValue method.
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // -----------------------------------------------------------------
        // 1. Successful conversion from String to Integer
        // -----------------------------------------------------------------
        ConfigValue goodValue = new ConfigValue() {
            public String getName() { return "my.int"; }
            public String getValue() { return "42"; }
            public String getRawValue() { return "42"; }
            public String getSourceName() { return "test"; }
            public int getSourceOrdinal() { return 100; }
        };
        Integer result = config.convertValue(goodValue, Converters.INTEGER);
        assertEquals(Integer.valueOf(42), result);

        // -----------------------------------------------------------------
        // 2. IllegalArgumentException when the converter cannot parse the value
        // -----------------------------------------------------------------
        ConfigValue badNumber = new ConfigValue() {
            public String getName() { return "my.int"; }
            public String getValue() { return "not-a-number"; }
            public String getRawValue() { return "not-a-number"; }
            public String getSourceName() { return "test"; }
            public int getSourceOrdinal() { return 100; }
        };
        try {
            config.convertValue(badNumber, Converters.INTEGER);
            fail("Expected IllegalArgumentException for non‑numeric value");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // 3. NoSuchElementException when the ConfigValue holds an empty string
        // -----------------------------------------------------------------
        ConfigValue emptyValue = new ConfigValue() {
            public String getName() { return "my.empty"; }
            public String getValue() { return ""; }
            public String getRawValue() { return ""; }
            public String getSourceName() { return "test"; }
            public int getSourceOrdinal() { return 100; }
        };
        try {
            config.convertValue(emptyValue, Converters.INTEGER);
            fail("Expected NoSuchElementException for empty string");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // 4. NoSuchElementException when the Converter returns null
        // -----------------------------------------------------------------
        ConfigValue nullReturning = new ConfigValue() {
            public String getName() { return "my.null"; }
            public String getValue() { return "some-value"; }
            public String getRawValue() { return "some-value"; }
            public String getSourceName() { return "test"; }
            public int getSourceOrdinal() { return 100; }
        };
        Converter<String> nullConverter = s -> null; // always returns null
        try {
            config.convertValue(nullReturning, nullConverter);
            fail("Expected NoSuchElementException when converter returns null");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }
}
