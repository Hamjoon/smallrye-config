package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withConverters_39_STest {

    // Simple POJO used for conversion testing
    static final class MyType {
        final String value;

        MyType(String value) {
            this.value = value;
        }
    }

    // Converter that turns a String into a MyType instance
    static final class MyTypeConverter implements Converter<MyType> {
        @Override
        public MyType convert(String value) {
            return value == null ? null : new MyType(value);
        }
    }

    @Test
    public void testWithConverters() {
        // Preserve any existing system property and set the test property
        String original = System.getProperty("my.prop");
        System.setProperty("my.prop", "hello");

        try {
            // Build a config that uses the default sources (including system properties)
            // and registers our custom converter via withConverters(...)
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                    .addDefaultSources()
                    .withConverters(new MyTypeConverter());

            // Verify the fluent API returns the same builder instance
            SmallRyeConfigBuilder returned = builder.withConverters(new MyTypeConverter());
            assertSame("withConverters should return the same builder instance", builder, returned);

            SmallRyeConfig config = builder.build();

            // Retrieve the value using the custom type; the converter should be invoked
            MyType result = config.getValue("my.prop", MyType.class);
            assertNotNull("Converted value must not be null", result);
            assertEquals("Converted value must contain the original string", "hello", result.value);
        } finally {
            // Restore the original system property state
            if (original != null) {
                System.setProperty("my.prop", original);
            } else {
                System.clearProperty("my.prop");
            }
        }
    }
}
