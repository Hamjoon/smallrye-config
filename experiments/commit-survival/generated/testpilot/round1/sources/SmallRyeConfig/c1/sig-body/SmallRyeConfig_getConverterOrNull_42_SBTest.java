package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converter;
import io.smallrye.config.Converters;
import org.junit.Test;

import java.net.URI;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConverterOrNull_42_SBTest {

    // a simple custom type for which we will register an explicit converter
    static class MyType {
        final String value;
        MyType(String value) { this.value = value; }
    }

    // explicit converter for MyType
    static class MyTypeConverter implements Converter<MyType> {
        @Override
        public MyType convert(String value) {
            return new MyType(value);
        }
    }

    @Test
    public void testGetConverterOrNull() {
        // Build a SmallRyeConfig with an explicit converter for MyType
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConverter(MyType.class, new MyTypeConverter())
                .build();

        // 1. Exact match – the custom converter should be returned
        Converter<MyType> myConv = config.getConverterOrNull(MyType.class);
        assertNotNull("Exact converter for MyType should not be null", myConv);
        assertTrue("Returned converter should be instance of MyTypeConverter",
                myConv instanceof MyTypeConverter);
        assertEquals("Conversion should produce expected MyType instance",
                "hello", myConv.convert("hello").value);

        // 2. Primitive handling – int.class should be wrapped to Integer.class
        Converter<Integer> intConv = config.getConverterOrNull(int.class);
        assertNotNull("Converter for primitive int should not be null", intConv);
        assertEquals("Primitive int conversion should work", Integer.valueOf(42),
                intConv.convert("42"));

        // 3. Array handling – String[] should be built from the String converter
        Converter<String[]> arrayConv = config.getConverterOrNull(String[].class);
        assertNotNull("Array converter for String[] should not be null", arrayConv);
        String[] result = arrayConv.convert("a,b,c");
        assertArrayEquals("Array conversion should split on commas",
                new String[] { "a", "b", "c" }, result);

        // 4. Implicit converter fallback – URI has an implicit converter
        Converter<URI> uriConv = config.getConverterOrNull(URI.class);
        assertNotNull("Implicit converter for URI should not be null", uriConv);
        URI uri = uriConv.convert("http://example.com");
        assertEquals("http://example.com", uri.toString());
    }
}
