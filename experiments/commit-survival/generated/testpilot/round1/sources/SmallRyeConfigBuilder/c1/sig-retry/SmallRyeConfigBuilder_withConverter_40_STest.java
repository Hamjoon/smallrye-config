package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withConverter_40_STest {

    // Simple POJO used for conversion testing
    static final class MyType {
        final String value;

        MyType(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyType)) return false;
            MyType myType = (MyType) o;
            return value.equals(myType.value);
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

    // Converter that turns a String into a MyType instance
    static final class MyTypeConverter implements Converter<MyType> {
        @Override
        public MyType convert(String value) {
            // For test purposes we just wrap the raw string
            return new MyType(value);
        }
    }

    @Test
    public void testWithConverter() {
        // 1️⃣ Create a ConfigSource that provides a single property
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.prop", "hello-world");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // 2️⃣ Build the configuration, registering the custom converter
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .withConverter(MyType.class, 200, new MyTypeConverter());

        SmallRyeConfig config = builder.build();

        // 3️⃣ Retrieve the value using the custom type – the converter should be invoked
        MyType result = config.getValue("my.prop", MyType.class);

        // 4️⃣ Verify that the conversion happened correctly
        assertEquals(new MyType("hello-world"), result);
    }
}
