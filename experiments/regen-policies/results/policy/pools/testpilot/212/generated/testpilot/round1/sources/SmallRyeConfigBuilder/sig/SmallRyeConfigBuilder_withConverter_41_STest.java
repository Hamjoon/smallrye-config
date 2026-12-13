package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withConverter_41_STest {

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

    @Test
    public void testWithConverter() {
        // Prepare a minimal ConfigSource that provides a single property
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.prop", "hello");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the configuration, registering a custom converter for MyType
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(source)
                .withConverter(MyType.class, 200, new Converter<MyType>() {
                    @Override
                    public MyType convert(String value) {
                        return new MyType(value);
                    }
                });

        SmallRyeConfig config = builder.build();

        // Verify that the custom converter is used
        MyType expected = new MyType("hello");
        MyType actual = config.getValue("my.prop", MyType.class);
        assertNotNull("Converted value should not be null", actual);
        assertEquals("Converted value should match expected", expected, actual);
    }
}
