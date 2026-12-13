package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_convert_39_SBUTest {

    // -----------------------------------------------------------------------
    // Helper types used in the test
    // -----------------------------------------------------------------------
    public static class FooBarConverter implements Converter<String> {
        @Override
        public String convert(final String value) {
            // ignore the input and always return "bar"
            return "bar";
        }
    }

    public static final class CustomValue {
        final int number;

        CustomValue(final int number) {
            this.number = number;
        }

        @Override
        public boolean equals(final Object o) {
            return o instanceof CustomValue && ((CustomValue) o).number == this.number;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(number);
        }

        @Override
        public String toString() {
            return "CustomValue[" + number + "]";
        }
    }

    public static class CustomValueConverter implements Converter<CustomValue> {
        @Override
        public CustomValue convert(final String value) {
            return new CustomValue(Integer.parseInt(value));
        }
    }

    // -----------------------------------------------------------------------
    // The single test method required by the task
    // -----------------------------------------------------------------------
    @Test
    public void testConvert() {
        // Build a SmallRyeConfig instance that knows about our custom converters.
        // The builder API in the version used by the test requires us to pass the
        // target type, the converter instance, and a map of existing converters.
        // An empty map is sufficient for this test.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()               // not strictly required for conversion, but a normal setup
                .addDiscoveredConverters()         // pick up built‑in converters
                .addConverter(String.class, new FooBarConverter(), Collections.emptyMap())
                .addConverter(CustomValue.class, new CustomValueConverter(), Collections.emptyMap())
                .build();

        // 1. Built‑in conversion (String → Integer)
        Integer intResult = config.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intResult);

        // 2. Custom String converter – should return the constant "bar"
        String stringResult = config.convert("any input", String.class);
        assertEquals("bar", stringResult);

        // 3. Custom type conversion (String → CustomValue)
        CustomValue customResult = config.convert("42", CustomValue.class);
        assertEquals(new CustomValue(42), customResult);

        // 4. Null handling – a null value must result in null, regardless of target type
        assertNull(config.convert(null, Integer.class));
        assertNull(config.convert(null, CustomValue.class));
    }
}
