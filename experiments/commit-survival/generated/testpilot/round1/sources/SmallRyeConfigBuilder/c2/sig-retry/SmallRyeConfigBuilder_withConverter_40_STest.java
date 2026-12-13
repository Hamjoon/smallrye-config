package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

public class SmallRyeConfigBuilder_withConverter_40_STest {

    // Simple type used for conversion testing
    static class MyType {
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

    // Converter that creates a MyType instance from the raw string
    static class MyTypeConverter implements Converter<MyType> {
        @Override
        public MyType convert(String value) {
            return new MyType(value);
        }
    }

    @Test
    public void testWithConverter() {
        // Create a config source that provides a single property
        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("my.prop", "hello");
            }

            @Override
            public String getValue(String name) {
                return getProperties().get(name);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build the configuration, registering the custom converter
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .withConverter(MyType.class, 200, new MyTypeConverter())
                .build();

        // Retrieve the property as MyType – the custom converter should be invoked
        MyType result = config.getValue("my.prop", MyType.class);
        assertEquals(new MyType("hello"), result);
    }
}
