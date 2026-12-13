package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_convert_39_SUTest {

    // Simple POJO used for a custom conversion test
    public static class CustomValue {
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

    // Converter that turns a String into a CustomValue by parsing an int
    public static class CustomValueConverter implements Converter<CustomValue> {
        @Override
        public CustomValue convert(String value) {
            return new CustomValue(Integer.parseInt(value));
        }
    }

    @Test
    public void testConvert() {
        // Build a SmallRyeConfig instance with a custom converter for CustomValue
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withConverter(CustomValue.class, 100, new CustomValueConverter())
                .build();

        // 1. Default conversion – String to Integer
        Integer intResult = config.convert("123", Integer.class);
        assertNotNull(intResult);
        assertEquals(Integer.valueOf(123), intResult);

        // 2. Default conversion – String to Boolean
        Boolean boolResult = config.convert("true", Boolean.class);
        assertNotNull(boolResult);
        assertTrue(boolResult);

        // 3. Custom conversion – String to CustomValue using the registered converter
        CustomValue customResult = config.convert("42", CustomValue.class);
        assertNotNull(customResult);
        assertEquals(new CustomValue(42), customResult);

        // 4. Null handling – converting a null value should return null (no NPE)
        assertNull(config.convert(null, String.class));
        assertNull(config.convert(null, CustomValue.class));
    }
}
