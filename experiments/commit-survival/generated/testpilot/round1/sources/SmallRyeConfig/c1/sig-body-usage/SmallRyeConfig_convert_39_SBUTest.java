package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_convert_39_SBUTest {

    // Simple POJO used for custom conversion tests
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
            return "MyValue{" + number + '}';
        }
    }

    // Custom converter that turns a String into a MyValue instance
    static final class MyValueConverter implements Converter<MyValue> {
        @Override
        public MyValue convert(String value) {
            return new MyValue(Integer.parseInt(value));
        }
    }

    @Test
    public void testConvert() {
        // Build a SmallRyeConfig instance with a custom converter for MyValue
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withConverter(MyValue.class, 100, new MyValueConverter())
                .build();

        // 1. Default conversion – Integer
        Integer intResult = config.convert("42", Integer.class);
        assertNotNull(intResult);
        assertEquals(Integer.valueOf(42), intResult);

        // 2. Custom conversion – MyValue
        MyValue myValueResult = config.convert("123", MyValue.class);
        assertNotNull(myValueResult);
        assertEquals(new MyValue(123), myValueResult);

        // 3. Null handling – should return null for any target type
        assertNull(config.convert(null, Integer.class));
        assertNull(config.convert(null, MyValue.class));
    }
}
