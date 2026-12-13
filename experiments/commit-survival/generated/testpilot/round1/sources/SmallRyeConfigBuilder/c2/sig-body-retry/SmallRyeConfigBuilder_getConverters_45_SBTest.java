package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_getConverters_45_SBTest {

    // A simple custom type used for the custom converter test
    static class MyType {
        final String value;

        MyType(String value) {
            this.value = value;
        }
    }

    @Test
    public void testGetConverters() {
        // Create a new builder – it should contain the default converters
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The map must never be null
        Map<Type, ConverterWithPriority> converters = builder.getConverters();
        assertNotNull("Converters map should not be null", converters);

        // Verify that a few well‑known default converters are present
        assertThat("Default converters should contain Integer.class",
                converters.keySet(), hasItem((Type) Integer.class));
        assertThat("Default converters should contain Boolean.class",
                converters.keySet(), hasItem((Type) Boolean.class));
        assertThat("Default converters should contain String.class",
                converters.keySet(), hasItem((Type) String.class));

        // Add a custom converter for MyType with a specific priority
        Converter<MyType> myTypeConverter = new Converter<MyType>() {
            @Override
            public MyType convert(String value) {
                return new MyType(value);
            }
        };
        builder.withConverter(MyType.class, 123, myTypeConverter);

        // Retrieve the map again – it should now contain the custom entry
        Map<Type, ConverterWithPriority> updatedConverters = builder.getConverters();
        assertNotNull("Updated converters map should not be null", updatedConverters);
        assertThat("Custom converter should be registered for MyType",
                updatedConverters.keySet(), hasItem((Type) MyType.class));

        // Verify that the stored ConverterWithPriority wraps the converter we supplied
        ConverterWithPriority cw = updatedConverters.get(MyType.class);
        assertNotNull("ConverterWithPriority for MyType should not be null", cw);
        // The actual Converter instance is stored inside the wrapper; we can check its class
        assertEquals("Wrapped converter should be the one we supplied",
                myTypeConverter.getClass(), cw.getConverter().getClass());

        // Verify that the priority is the one we set (123)
        // ConverterWithPriority exposes the priority as a public field in this version
        assertEquals("Priority should match the value supplied to withConverter",
                123, cw.priority);
    }
}
