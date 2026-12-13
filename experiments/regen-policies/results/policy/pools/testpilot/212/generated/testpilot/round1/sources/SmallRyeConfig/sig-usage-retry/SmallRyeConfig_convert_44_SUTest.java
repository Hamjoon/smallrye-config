package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_convert_44_SUTest {

    // Simple custom type used for conversion testing
    static class MyValue {
        private final int value;

        MyValue(int value) {
            this.value = value;
        }

        int getValue() {
            return value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyValue)) return false;
            MyValue myValue = (MyValue) o;
            return value == myValue.value;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(value);
        }
    }

    @Test
    public void testConvert() {
        // Build a SmallRyeConfig instance with a custom converter for MyValue.
        // The SmallRyeConfigBuilder API used in the test environment provides
        // an overload that takes the target type and the converter (priority
        // is optional and not required for the test).
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConverter(MyValue.class, new Converter<MyValue>() {
                    @Override
                    public MyValue convert(String value) {
                        return new MyValue(Integer.parseInt(value));
                    }
                })
                .build();

        // Test conversion of a built‑in type (Boolean)
        Boolean boolResult = config.convert("true", Boolean.class);
        assertNotNull("Boolean conversion returned null", boolResult);
        assertTrue("Boolean conversion did not produce true", boolResult);

        // Test conversion of the custom type using the registered converter
        MyValue myValueResult = config.convert("42", MyValue.class);
        assertNotNull("Custom MyValue conversion returned null", myValueResult);
        assertEquals("Custom MyValue conversion produced wrong value", 42, myValueResult.getValue());

        // Verify that the same converter works for another value
        MyValue another = config.convert("7", MyValue.class);
        assertEquals("Custom MyValue conversion produced wrong value for second input", new MyValue(7), another);
    }
}
