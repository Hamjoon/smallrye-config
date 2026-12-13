package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_convert_39_SUTest {

    // Simple value class used for custom conversion testing
    static final class MyValue {
        final int number;

        MyValue(int number) {
            this.number = number;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyValue)) return false;
            MyValue other = (MyValue) o;
            return this.number == other.number;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(number);
        }

        @Override
        public String toString() {
            return "MyValue{" + "number=" + number + '}';
        }
    }

    // Custom converter that turns a numeric string into a MyValue instance
    static final class MyValueConverter implements Converter<MyValue> {
        @Override
        public MyValue convert(String value) {
            return new MyValue(Integer.parseInt(value));
        }
    }

    @Test
    public void testConvert() {
        // Build a SmallRyeConfig instance with the custom converter registered
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withConverter(MyValue.class, 100, new MyValueConverter())
                .build();

        // Test conversion using the custom converter
        MyValue result = config.convert("42", MyValue.class);
        assertEquals(new MyValue(42), result);

        // Test conversion using a built‑in converter (String → Boolean)
        Boolean boolResult = config.convert("true", Boolean.class);
        assertTrue(boolResult);
    }
}
