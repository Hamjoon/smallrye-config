package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfigBuilder#withConverter(Class, int, Converter)}.
 */
public class SmallRyeConfigBuilder_withConverter_40_STest {

    // Simple POJO used for conversion testing
    static final class MyClass {
        final String value;

        MyClass(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyClass)) return false;
            MyClass other = (MyClass) o;
            return value.equals(other.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }

        @Override
        public String toString() {
            return "MyClass{" + "value='" + value + '\'' + '}';
        }
    }

    @Test
    public void testWithConverter() {
        // --- 1. Define a custom converter for MyClass -----------------
        Converter<MyClass> myConverter = new Converter<MyClass>() {
            @Override
            public MyClass convert(String value) {
                return new MyClass(value);
            }
        };

        // --- 2. Create a minimal ConfigSource that supplies a string value ---
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.custom", "hello");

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
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                // Ensure it is consulted before default sources
                return 500;
            }
        };

        // --- 3. Build the configuration, registering the converter ----------
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withConverter(MyClass.class, 100, myConverter) // priority is arbitrary for this test
                .addConfigSource(testSource);

        SmallRyeConfig config = builder.build();

        // --- 4. Retrieve the value as MyClass and verify conversion ----------
        MyClass result = config.getValue("my.custom", MyClass.class);
        assertNotNull("Converted value should not be null", result);
        assertEquals("Converted value should contain the original string", "hello", result.value);
        // Also verify that the equals implementation works as expected
        assertEquals(new MyClass("hello"), result);
    }
}
