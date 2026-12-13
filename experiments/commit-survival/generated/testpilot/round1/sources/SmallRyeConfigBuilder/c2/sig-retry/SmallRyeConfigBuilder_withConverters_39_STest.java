package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.spi.Converter;               // corrected import
import org.eclipse.microprofile.config.spi.ConfigSource; // corrected import
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfigBuilder#withConverters(Converter[])}.
 */
public class SmallRyeConfigBuilder_withConverters_39_STest {

    // Simple POJO used for a custom conversion test
    static final class MyNumber {
        final int value;

        MyNumber(int value) {
            this.value = value;
        }
    }

    @Test
    public void testWithConverters() {
        // 1. Create a ConfigSource that supplies a single property
        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("my.prop", "42");
            }

            @Override
            public String getValue(String name) {
                return "my.prop".equals(name) ? "42" : null;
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

        // 2. Define a custom Converter for MyNumber
        Converter<MyNumber> myNumberConverter = new Converter<MyNumber>() {
            @Override
            public MyNumber convert(String value) {
                // simple conversion: parse the string as an int and wrap it
                return new MyNumber(Integer.parseInt(value));
            }
        };

        // 3. Build the configuration, registering the source and the custom converter
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .withConverters(new Converter<?>[] { myNumberConverter })
                .build();

        // 4. Retrieve the value using the custom type and verify the conversion was applied
        MyNumber result = config.getValue("my.prop", MyNumber.class);
        assertNotNull("Converted value should not be null", result);
        assertEquals("Converted value should match the integer parsed from the property", 42, result.value);
    }
}
