package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.Converter;   // fixed import
import io.smallrye.config.PropertiesConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withConverters_40_STest {

    // Simple type used for conversion testing
    static final class MyType {
        final String value;

        MyType(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyType)) return false;
            MyType other = (MyType) o;
            return value.equals(other.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }

        @Override
        public String toString() {
            return "MyType{" + "value='" + value + '\'' + '}';
        }
    }

    @Test
    public void testWithConverters() {
        // 1. Prepare a custom converter for MyType
        Converter<MyType> myConverter = new Converter<MyType>() {
            @Override
            public MyType convert(String value) {
                return new MyType(value);
            }
        };

        // 2. Create a config source that contains a property to be converted
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "test-value");
        ConfigSource source = new PropertiesConfigSource(props, 100);

        // 3. Build the configuration, registering the custom converter
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(source)
                .withConverters(new Converter<?>[]{myConverter})
                .build();

        // 4. Retrieve the value as MyType – the custom converter should be invoked
        MyType expected = new MyType("test-value");
        MyType actual = config.getValue("my.prop", MyType.class);

        // 5. Verify that the conversion result matches the expectation
        assertEquals("The custom converter should convert the string to MyType", expected, actual);
    }
}
