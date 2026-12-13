package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.ConfigException;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;

/**
 * Tests for {@link SmallRyeConfigBuilder#withConverters(Converter[])}.
 */
public class SmallRyeConfigBuilder_withConverters_39_SBTest {

    /**
     * Verifies that a valid converter is registered and that an invalid converter
     * (one for which {@code Converters.getConverterType} returns {@code null})
     * causes the expected {@link ConfigException} to be thrown.
     */
    @Test
    public void testWithConverters() {
        // ----- successful registration -------------------------------------------------
        MyStringConverter stringConverter = new MyStringConverter();
        SmallRyeConfigBuilder builderSuccess = new SmallRyeConfigBuilder()
                .withConverters(new Converter<?>[] { stringConverter });

        SmallRyeConfig configSuccess = (SmallRyeConfig) builderSuccess.build();

        // The config should return the exact same converter instance for String.class
        assertThat("Converter for String should be the one we supplied",
                configSuccess.getConverter(String.class), Matchers.sameInstance(stringConverter));

        // ----- failure when converter type cannot be determined -------------------------
        RawConverter rawConverter = new RawConverter();
        SmallRyeConfigBuilder builderFailure = new SmallRyeConfigBuilder();

        try {
            builderFailure.withConverters(new Converter<?>[] { rawConverter });
            fail("Expected ConfigException because the converter type cannot be resolved");
        } catch (ConfigException expected) {
            // Verify that the exception message mentions the offending converter
            assertTrue("Exception message should contain the converter class name",
                    expected.getMessage().contains(RawConverter.class.getName()));
        }
    }

    // -------------------------------------------------------------------------
    // Helper converter implementations
    // -------------------------------------------------------------------------

    /**
     * A simple {@link Converter} for {@link String} values.
     */
    public static class MyStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * A raw (non‑generic) converter that deliberately does not expose a target type.
     * {@code Converters.getConverterType} will return {@code null} for this class,
     * triggering the error path in {@code SmallRyeConfigBuilder#withConverters}.
     */
    @SuppressWarnings("rawtypes")
    public static class RawConverter implements Converter {
        @Override
        public Object convert(String value) {
            return value;
        }
    }
}
