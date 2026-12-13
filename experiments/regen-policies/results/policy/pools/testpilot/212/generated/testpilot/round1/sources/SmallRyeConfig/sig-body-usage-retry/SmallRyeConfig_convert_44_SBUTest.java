package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_convert_44_SBUTest {

    // Simple POJO used for custom conversion
    static class MyNumber {
        final int value;

        MyNumber(int value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyNumber)) return false;
            MyNumber other = (MyNumber) o;
            return this.value == other.value;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(value);
        }
    }

    // Converter that adds 10 to the parsed integer
    static class MyNumberConverter implements Converter<MyNumber> {
        @Override
        public MyNumber convert(String value) {
            return new MyNumber(Integer.parseInt(value) + 10);
        }
    }

    @Test
    public void testConvert() {
        // Build a SmallRyeConfig instance with the custom converter registered.
        // The withConverter method requires a priority argument (int) in addition to the type and converter.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withConverter(MyNumber.class, 100, new MyNumberConverter())
                .build();

        // 1. Built‑in conversion (String → Integer) should work
        Integer intResult = config.convert("42", Integer.class);
        assertNotNull(intResult);
        assertEquals(Integer.valueOf(42), intResult);

        // 2. Custom conversion should be applied
        MyNumber customResult = config.convert("5", MyNumber.class);
        assertNotNull(customResult);
        assertEquals(new MyNumber(15), customResult); // 5 + 10 = 15

        // 3. Null value should yield null (no conversion attempted)
        assertNull(config.convert(null, String.class));
    }
}
