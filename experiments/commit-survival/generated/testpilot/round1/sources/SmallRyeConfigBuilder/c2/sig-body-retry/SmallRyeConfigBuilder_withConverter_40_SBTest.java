package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withConverter_40_SBTest {

    // Simple type used for the conversion test
    public static class MyType {
        final String value;

        MyType(String value) {
            this.value = value;
        }
    }

    // Converter that turns a String into a MyType instance
    public static class MyTypeConverter implements Converter<MyType> {
        @Override
        public MyType convert(String value) {
            return new MyType(value);
        }
    }

    @Test
    public void testWithConverter() {
        // 1. Create a ConfigSource that provides a single property "my.prop=hello"
        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("my.prop", "hello");
            }

            @Override
            public String getValue(String name) {
                return "my.prop".equals(name) ? "hello" : null;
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

        // 2. Build the configuration, registering the custom converter
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(source)
                .withConverter(MyType.class, 500, new MyTypeConverter());

        SmallRyeConfig config = builder.build();

        // 3. Retrieve the value using the custom type – the registered converter should be invoked
        MyType result = config.getValue("my.prop", MyType.class);

        // 4. Verify that the conversion happened correctly
        assertNotNull("Converted value should not be null", result);
        assertEquals("Converted value should contain the original string", "hello", result.value);
    }
}
