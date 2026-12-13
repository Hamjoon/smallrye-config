package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config.ConfigValue;               // fixed import
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfig#convertValue(ConfigValue, Converter)}.
 */
public class SmallRyeConfig_convertValue_16_SBDTest {

    @Test
    public void testConvertValue() {
        // Build a minimal SmallRyeConfig instance (no real sources are needed for this test)
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        /* -------------------------------------------------
         * 1. Normal conversion – non‑null value, converter works
         * ------------------------------------------------- */
        @SuppressWarnings("unchecked")
        ConfigValue cvNormal = Mockito.mock(ConfigValue.class);
        Mockito.when(cvNormal.hasProblems()).thenReturn(false);
        Mockito.when(cvNormal.getValue()).thenReturn("hello");
        Mockito.when(cvNormal.getNameProfiled()).thenReturn("my.prop");

        Converter<String> identity = s -> s; // simple identity converter

        String result = config.convertValue(cvNormal, identity);
        assertEquals("hello", result);

        /* -------------------------------------------------
         * 2. Empty string value – should raise a ConfigException
         * ------------------------------------------------- */
        @SuppressWarnings("unchecked")
        ConfigValue cvEmpty = Mockito.mock(ConfigValue.class);
        Mockito.when(cvEmpty.hasProblems()).thenReturn(false);
        Mockito.when(cvEmpty.getValue()).thenReturn("");
        Mockito.when(cvEmpty.getNameProfiled()).thenReturn("empty.prop");

        try {
            config.convertValue(cvEmpty, identity);
            fail("Expected a RuntimeException for empty string property");
        } catch (RuntimeException e) {
            // The exact type is an internal ConfigException, but we only need to verify that an exception is thrown
            assertThat(e.getMessage(), containsString("empty"));
        }

        /* -------------------------------------------------
         * 3. Null value – converter receives empty string and returns a value
         * ------------------------------------------------- */
        @SuppressWarnings("unchecked")
        ConfigValue cvNull = Mockito.mock(ConfigValue.class);
        Mockito.when(cvNull.hasProblems()).thenReturn(false);
        Mockito.when(cvNull.getValue()).thenReturn(null);
        Mockito.when(cvNull.getNameProfiled()).thenReturn("null.prop");

        Converter<String> nullToDefault = s -> "default"; // converts empty string to "default"

        String nullResult = config.convertValue(cvNull, nullToDefault);
        assertEquals("default", nullResult);

        /* -------------------------------------------------
         * 4. Converter returns null for a defined (non‑null) value – should raise a ConfigException
         * ------------------------------------------------- */
        @SuppressWarnings("unchecked")
        ConfigValue cvDefined = Mockito.mock(ConfigValue.class);
        Mockito.when(cvDefined.hasProblems()).thenReturn(false);
        Mockito.when(cvDefined.getValue()).thenReturn("something");
        Mockito.when(cvDefined.getNameProfiled()).thenReturn("defined.prop");

        Converter<String> returnsNull = s -> null; // deliberately returns null

        try {
            config.convertValue(cvDefined, returnsNull);
            fail("Expected a RuntimeException because converter returned null");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(), containsString("converterReturnedNull"));
        }

        /* -------------------------------------------------
         * 5. Converter throws IllegalArgumentException – should be wrapped by ConfigMessages
         * ------------------------------------------------- */
        @SuppressWarnings("unchecked")
        ConfigValue cvBad = Mockito.mock(ConfigValue.class);
        Mockito.when(cvBad.hasProblems()).thenReturn(false);
        Mockito.when(cvBad.getValue()).thenReturn("bad");
        Mockito.when(cvBad.getNameProfiled()).thenReturn("bad.prop");

        Converter<Integer> illegalConverter = s -> {
            throw new IllegalArgumentException("cannot convert");
        };

        try {
            config.convertValue(cvBad, illegalConverter);
            fail("Expected a RuntimeException due to illegal conversion");
        } catch (RuntimeException e) {
            // The message should contain the original IllegalArgumentException message
            assertThat(e.getMessage(), containsString("cannot convert"));
        }
    }
}
