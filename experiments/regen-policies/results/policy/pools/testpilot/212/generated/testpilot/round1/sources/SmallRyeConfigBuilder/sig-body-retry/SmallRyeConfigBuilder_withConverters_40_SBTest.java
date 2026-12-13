package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfigBuilder#withConverters(Converter[])}.
 */
public class SmallRyeConfigBuilder_withConverters_40_SBTest {

    /**
     * Verifies that a valid converter is registered and that an invalid (type‑unresolvable) converter
     * causes the expected exception.
     */
    @Test
    public void testWithConverters() {
        // -------------------------------------------------
        // 1. Successful registration of a concrete converter
        // -------------------------------------------------
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        MyStringConverter stringConv = new MyStringConverter();

        // the method under test
        builder.withConverters(new Converter<?>[] { stringConv });

        // Build a config and retrieve the converter via the public API
        SmallRyeConfig config = builder.build();
        Converter<?> retrieved = config.getConverter(String.class);

        assertNotNull("Converter for String should be present", retrieved);
        // The builder stores the exact instance we supplied
        assertSame("The stored converter should be the same instance supplied", stringConv, retrieved);

        // -------------------------------------------------
        // 2. Failure when the converter's target type cannot be resolved
        // -------------------------------------------------
        BadConverter badConv = new BadConverter();

        try {
            new SmallRyeConfigBuilder().withConverters(new Converter<?>[] { badConv });
            fail("Expected an exception because the converter's target type cannot be determined");
        } catch (RuntimeException e) {
            // The builder throws the exception produced by ConfigMessages.msg.unableToAddConverter(...)
            // Verify that the message mentions the offending converter class.
            assertThat(e.getMessage(), Matchers.containsString(BadConverter.class.getName()));
        }
    }

    // -------------------------------------------------------------------------
    // Helper converter implementations used by the test
    // -------------------------------------------------------------------------

    /**
     * A simple, concrete {@link Converter} for {@link String}.
     */
    public static class MyStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value; // identity conversion – sufficient for the test
        }
    }

    /**
     * A converter that does *not* expose a concrete generic type (raw implementation).
     * {@link Converters#getConverterType(Class)} will return {@code null} for this class,
     * triggering the error path in {@code SmallRyeConfigBuilder#withConverters}.
     */
    @SuppressWarnings("rawtypes")
    public static class BadConverter implements Converter {
        @Override
        public Object convert(String value) {
            return null;
        }
    }
}
