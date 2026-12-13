package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_convert_41_SUTest {

    // Simple value class used for the custom conversion test
    static final class MyValue {
        final int length;

        MyValue(int length) {
            this.length = length;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyValue)) return false;
            MyValue other = (MyValue) o;
            return this.length == other.length;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(length);
        }

        @Override
        public String toString() {
            return "MyValue[length=" + length + "]";
        }
    }

    // Converter that creates a MyValue instance whose length is the length of the input string
    static final class MyValueConverter implements Converter<MyValue> {
        @Override
        public MyValue convert(String value) {
            return new MyValue(value != null ? value.length() : 0);
        }
    }

    @Test
    public void testConvert() {
        // Build a SmallRyeConfig instance and register the custom converter
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                // Register the custom converter with a priority (the exact value is not important for the test)
                .withConverter(MyValue.class, 100, new MyValueConverter())
                .build();

        // 1. Verify that the built‑in Integer converter works
        Integer intResult = config.convert("42", Integer.class);
        assertNotNull(intResult);
        assertEquals(Integer.valueOf(42), intResult);

        // 2. Verify that our custom converter is invoked
        MyValue expected = new MyValue("hello".length());
        MyValue actual = config.convert("hello", MyValue.class);
        assertNotNull(actual);
        assertEquals(expected, actual);
    }
}
