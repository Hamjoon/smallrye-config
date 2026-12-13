package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.common.ConfigValueImpl;
import io.smallrye.config.common.Converter;
import io.smallrye.config.common.ConfigException;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class SmallRyeConfig_convertValue_17_SBTest {

    @Test
    public void testConvertValue() {
        // Build a minimal config instance – no sources are required for convertValue()
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // -----------------------------------------------------------------
        // 1. Successful conversion of a non‑null value
        // -----------------------------------------------------------------
        ConfigValueImpl cv1 = ConfigValueImpl.builder()
                .withName("my.int")
                .withValue("42")
                .build();

        Converter<Integer> intConverter = Integer::valueOf;
        Integer result = config.convertValue(cv1, intConverter);
        assertEquals(Integer.valueOf(42), result);

        // -----------------------------------------------------------------
        // 2. Converter throws IllegalArgumentException → ConfigException
        // -----------------------------------------------------------------
        ConfigValueImpl cv2 = ConfigValueImpl.builder()
                .withName("my.int")
                .withValue("not-a-number")
                .build();

        try {
            config.convertValue(cv2, intConverter);
            fail("Expected ConfigException because the converter cannot parse the value");
        } catch (ConfigException e) {
            // The message is produced by ConfigMessages.msg.converterException(...)
            assertTrue(e.getMessage().contains("not-a-number"));
        }

        // -----------------------------------------------------------------
        // 3. Null config value → converter receives empty string and throws,
        //    which should be turned into NoSuchElementException
        // -----------------------------------------------------------------
        ConfigValueImpl cv3 = ConfigValueImpl.builder()
                .withName("missing.prop")
                .withValue(null)          // simulate missing property
                .build();

        Converter<String> emptyStringRejectingConverter = s -> {
            if (s.isEmpty()) {
                throw new IllegalArgumentException("empty not allowed");
            }
            return s;
        };

        try {
            config.convertValue(cv3, emptyStringRejectingConverter);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException e) {
            // Message comes from ConfigMessages.msg.propertyNotFound(...)
            assertTrue(e.getMessage().contains("missing.prop"));
        }

        // -----------------------------------------------------------------
        // 4. Empty string value with a converter that returns null → ConfigException
        // -----------------------------------------------------------------
        ConfigValueImpl cv4 = ConfigValueImpl.builder()
                .withName("empty.prop")
                .withValue("")
                .build();

        Converter<String> nullReturningConverter = s -> null; // deliberately returns null

        try {
            config.convertValue(cv4, nullReturningConverter);
            fail("Expected ConfigException because converter returned null for empty string");
        } catch (ConfigException e) {
            // The message is produced by ConfigMessages.msg.propertyEmptyString(...)
            assertTrue(e.getMessage().contains("empty.prop"));
        }
    }
}
