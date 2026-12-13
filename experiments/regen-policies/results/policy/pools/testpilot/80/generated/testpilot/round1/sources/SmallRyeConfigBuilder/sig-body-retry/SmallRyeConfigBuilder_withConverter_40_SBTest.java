package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import org.eclipse.microprofile.config.spi.ConfigSource;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfigBuilder#withConverter(Class, int, Converter)}.
 */
public class SmallRyeConfigBuilder_withConverter_40_SBTest {

    @Test
    public void testWithConverter() {
        // -----------------------------------------------------------------
        // 1. Build a configuration source that provides a single property
        // -----------------------------------------------------------------
        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("my.prop", "hello");
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getValue(String key) {
                return "my.prop".equals(key) ? "hello" : null;
            }

            @Override
            public String getName() {
                return "test-source";
            }
        };

        // -----------------------------------------------------------------
        // 2. Define a simple type and a converter for it
        // -----------------------------------------------------------------
        class MyType {
            final String value;

            MyType(String value) {
                this.value = value;
            }

            @Override
            public boolean equals(Object o) {
                return o instanceof MyType && ((MyType) o).value.equals(this.value);
            }

            @Override
            public int hashCode() {
                return value.hashCode();
            }

            @Override
            public String toString() {
                return "MyType[" + value + "]";
            }
        }

        Converter<MyType> myTypeConverter = new Converter<MyType>() {
            @Override
            public MyType convert(String value) {
                return new MyType(value);
            }
        };

        // -----------------------------------------------------------------
        // 3. Register the source and the converter with the builder
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .withConverter(MyType.class, 200, myTypeConverter);

        // -----------------------------------------------------------------
        // 4. Build the configuration and verify conversion works
        // -----------------------------------------------------------------
        SmallRyeConfig config = builder.build();

        MyType expected = new MyType("hello");
        MyType actual = config.getValue("my.prop", MyType.class);

        assertEquals("The custom converter should be used to produce MyType", expected, actual);
    }
}
