package io.smallrye.config;

import io.smallrye.config.common.ConverterWithPriority;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config.Converters;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Type;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfigBuilder#getConverters()}.
 */
public class SmallRyeConfigBuilder_getConverters_45_STest {

    // ----------------------------------------------------------------------
    // Helper types used in the test
    // ----------------------------------------------------------------------
    static class MyType {
        // simple placeholder class
    }

    static class MyTypeConverter implements Converter<MyType> {
        @Override
        public MyType convert(String value) {
            // For the purpose of the test we just ignore the input
            return new MyType();
        }
    }

    @Test
    public void testGetConverters() {
        // Create a builder with the default configuration
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Register a custom converter for MyType with a high priority
        builder.withConverter(MyType.class, 500, new MyTypeConverter());

        // Retrieve the converters map
        Map<Type, ConverterWithPriority> converters = builder.getConverters();

        // ------------------------------------------------------------------
        // Basic sanity checks
        // ------------------------------------------------------------------
        assertNotNull("Converters map must not be null", converters);
        assertFalse("Converters map must contain at least one entry", converters.isEmpty());

        // ------------------------------------------------------------------
        // Verify that a standard converter (e.g., Integer) is present
        // ------------------------------------------------------------------
        assertThat("Converters should contain a mapping for Integer.class",
                converters.keySet(), Matchers.hasItem((Type) Integer.class));

        ConverterWithPriority intConv = converters.get(Integer.class);
        assertNotNull("Converter for Integer must not be null", intConv);
        assertThat("Integer converter should be an instance of Converters.IntegerConverter",
                intConv.getConverter(), Matchers.instanceOf(Converters.IntegerConverter.class));

        // ------------------------------------------------------------------
        // Verify that the custom MyType converter is correctly registered
        // ------------------------------------------------------------------
        assertThat("Converters should contain a mapping for MyType.class",
                converters.keySet(), Matchers.hasItem((Type) MyType.class));

        ConverterWithPriority myTypeConv = converters.get(MyType.class);
        assertNotNull("Converter for MyType must not be null", myTypeConv);
        assertThat("MyType converter should be an instance of MyTypeConverter",
                myTypeConv.getConverter(), Matchers.instanceOf(MyTypeConverter.class));
    }
}
