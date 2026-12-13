package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_convert_41_SBUTest {

    // Simple POJO used for a custom conversion test
    static final class CustomValue {
        final int number;

        CustomValue(int number) {
            this.number = number;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CustomValue)) return false;
            return number == ((CustomValue) o).number;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(number);
        }

        @Override
        public String toString() {
            return "CustomValue{" + "number=" + number + '}';
        }
    }

    // Converter that turns a numeric string into a CustomValue instance
    static final class CustomValueConverter implements Converter<CustomValue> {
        @Override
        public CustomValue convert(String value) {
            return new CustomValue(Integer.parseInt(value));
        }
    }

    @Test
    public void testConvert() {
        // -----------------------------------------------------------------
        // 1. Verify built‑in converters (e.g. Boolean, Integer) work as expected
        // -----------------------------------------------------------------
        SmallRyeConfig builtIn = new SmallRyeConfigBuilder().build();

        Boolean bool = builtIn.convert("true", Boolean.class);
        assertNotNull(bool);
        assertTrue(bool);

        Integer intVal = builtIn.convert("42", Integer.class);
        assertNotNull(intVal);
        assertEquals(Integer.valueOf(42), intVal);

        // Null input must yield null, regardless of target type
        assertNull(builtIn.convert(null, String.class));
        assertNull(builtIn.convert(null, Integer.class));

        // -----------------------------------------------------------------
        // 2. Verify a user‑provided converter is discovered and used
        // -----------------------------------------------------------------
        SmallRyeConfig withCustom = new SmallRyeConfigBuilder()
                // the builder requires a priority argument (e.g., 100)
                .withConverter(CustomValue.class, 100, new CustomValueConverter())
                .build();

        CustomValue cv = withCustom.convert("123", CustomValue.class);
        assertNotNull(cv);
        assertEquals(new CustomValue(123), cv);

        // Ensure that the custom converter does not interfere with built‑in ones
        String str = withCustom.convert("hello", String.class);
        assertEquals("hello", str);
    }
}
