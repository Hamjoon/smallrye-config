package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.NoSuchElementException;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_convertValue_16_SBDTest {

    /**
     * Helper that creates a minimal {@link ConfigValue} implementation.
     *
     * @param name   property name
     * @param value  raw string value (may be {@code null} or empty)
     * @return a {@link ConfigValue} instance suitable for {@code SmallRyeConfig.convertValue}
     */
    private static ConfigValue cv(String name, String value) {
        return new ConfigValue() {
            @Override
            public String getName() {
                return name;
            }

            @Override
            public String getValue() {
                // In SmallRyeConfig the {@code getValue()} method returns the *raw* value.
                // For the purpose of the test we simply return the supplied value.
                return value;
            }

            @Override
            public String getRawValue() {
                return value;
            }

            @Override
            public String getSourceName() {
                return "source";
            }

            @Override
            public int getSourceOrdinal() {
                return 100;
            }
        };
    }

    @Test
    public void testConvertValue() {
        // Build a minimal config instance – we only need the convertValue method.
        SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultSources().build();

        /* -------------------------------------------------
         * 1. Successful conversion (String -> Integer)
         * ------------------------------------------------- */
        ConfigValue cvSuccess = cv("test.int", "123");
        Converter<Integer> intConverter = Integer::valueOf;
        Integer intResult = config.convertValue(cvSuccess, intConverter);
        assertEquals(Integer.valueOf(123), intResult);

        /* -------------------------------------------------
         * 2. IllegalArgumentException wrapped by ConfigException
         *    (value cannot be parsed as Integer)
         * ------------------------------------------------- */
        ConfigValue cvBad = cv("test.bad", "abc");
        try {
            config.convertValue(cvBad, intConverter);
            fail("Expected a ConfigException caused by IllegalArgumentException");
        } catch (Exception e) {
            // The message should contain the property name and the original cause message.
            assertThat(e.getMessage(), containsString("test.bad"));
            assertThat(e.getMessage(), containsString("abc"));
        }

        /* -------------------------------------------------
         * 3. Missing property (null value) → NoSuchElementException
         * ------------------------------------------------- */
        ConfigValue cvMissing = cv("test.missing", null); // simulate a missing property
        // Converter that throws IllegalArgumentException when given an empty string
        Converter<Integer> rejectEmpty = v -> {
            if (v == null || v.isEmpty()) {
                throw new IllegalArgumentException("empty");
            }
            return Integer.valueOf(v);
        };
        try {
            config.convertValue(cvMissing, rejectEmpty);
            fail("Expected NoSuchElementException for a missing property");
        } catch (NoSuchElementException e) {
            assertThat(e.getMessage(), containsString("test.missing"));
        }

        /* -------------------------------------------------
         * 4. Empty string value → propertyEmptyString ConfigException
         * ------------------------------------------------- */
        ConfigValue cvEmpty = cv("test.empty", ""); // empty string
        // Converter that simply returns null (simulating a converter that cannot handle the value)
        Converter<Integer> returnNull = v -> null;
        try {
            config.convertValue(cvEmpty, returnNull);
            fail("Expected a ConfigException for an empty string property");
        } catch (Exception e) {
            // The message produced by ConfigMessages.msg.propertyEmptyString contains the word "empty"
            assertThat(e.getMessage(), containsString("empty"));
        }

        /* -------------------------------------------------
         * 5. Non‑empty value but converter returns null → converterReturnedNull ConfigException
         * ------------------------------------------------- */
        ConfigValue cvNonEmpty = cv("test.nonempty", "456");
        try {
            config.convertValue(cvNonEmpty, returnNull);
            fail("Expected a ConfigException because the converter returned null");
        } catch (Exception e) {
            // The message should mention that the converter returned null.
            assertThat(e.getMessage(), containsString("converterReturnedNull"));
        }
    }
}
