package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_convert_44_SBTest {

    // Simple custom type used to verify that a user‑provided converter is honoured.
    static class MyCustom {
        private final String value;

        MyCustom(String value) {
            this.value = value;
        }

        String getValue() {
            return value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyCustom)) return false;
            MyCustom other = (MyCustom) o;
            return value.equals(other.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }
    }

    @Test
    public void testConvert() {
        // Default configuration – built‑in converters are available.
        SmallRyeConfig defaultConfig = new SmallRyeConfigBuilder().build();

        // Integer conversion
        Integer intResult = defaultConfig.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intResult);

        // Boolean conversion
        Boolean boolResult = defaultConfig.convert("true", Boolean.class);
        assertTrue(boolResult);

        // Null input should yield null (no conversion performed)
        String nullResult = defaultConfig.convert(null, String.class);
        assertNull(nullResult);

        // Configuration with a user‑supplied converter for a custom type.
        // The builder API in the version used by the test requires an additional
        // map argument (normally used for internal priority handling).  Supplying
        // an empty map is sufficient for the test.
        Map<Type, Object> dummyConverterMap = new HashMap<>();

        SmallRyeConfig customConfig = new SmallRyeConfigBuilder()
                .addConverter(MyCustom.class,
                        (Converter<MyCustom>) s -> new MyCustom(s),
                        dummyConverterMap)
                .build();

        MyCustom customResult = customConfig.convert("hello-world", MyCustom.class);
        assertEquals(new MyCustom("hello-world"), customResult);
    }
}
