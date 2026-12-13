package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converter;
import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URI;

public class SmallRyeConfig_getConverterOrNull_44_SBTest {

    // a simple custom type for which we will register an explicit converter
    public static class MyType {
        final String value;
        MyType(String value) { this.value = value; }
        @Override public boolean equals(Object o) {
            return (o instanceof MyType) && ((MyType) o).value.equals(this.value);
        }
        @Override public int hashCode() { return value.hashCode(); }
    }

    // explicit converter for MyType
    public static class MyTypeConverter implements Converter<MyType> {
        @Override
        public MyType convert(String value) {
            return new MyType(value);
        }
    }

    @Test
    public void testGetConverterOrNull() {
        // Build a SmallRyeConfig with an explicit converter for MyType
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withConverter(MyType.class, 100, new MyTypeConverter())
                .build();

        // 1. Exact converter – should return the converter we registered
        Converter<MyType> myConv = config.getConverterOrNull(MyType.class);
        assertNotNull("Exact converter for MyType should not be null", myConv);
        assertTrue("Exact converter should be instance of MyTypeConverter",
                myConv instanceof MyTypeConverter);
        // verify conversion works
        MyType result = myConv.convert("test");
        assertEquals(new MyType("test"), result);

        // 2. Primitive handling – int.class should delegate to Integer.class converter
        Converter<Integer> intObjConv = config.getConverterOrNull(Integer.class);
        assertNotNull("Converter for Integer should not be null", intObjConv);
        Converter<Integer> intPrimConv = config.getConverterOrNull(int.class);
        assertNotNull("Converter for primitive int should not be null", intPrimConv);
        // they should be the same instance (or at least of the same class)
        assertEquals(intObjConv.getClass(), intPrimConv.getClass());

        // 3. Array handling – Integer[].class should return an array converter
        @SuppressWarnings("unchecked")
        Converter<Integer[]> intArrayConv = (Converter<Integer[]>) config.getConverterOrNull(Integer[].class);
        assertNotNull("Array converter for Integer[] should not be null", intArrayConv);
        // simple conversion test: "1,2,3" -> Integer[]{1,2,3}
        Integer[] array = intArrayConv.convert("1,2,3");
        assertArrayEquals(new Integer[]{1, 2, 3}, array);

        // 4. Implicit converter – a type that has no explicit converter but is supported implicitly
        Converter<URI> uriConv = config.getConverterOrNull(URI.class);
        assertNotNull("Implicit converter for java.net.URI should not be null", uriConv);
        URI uri = uriConv.convert("http://example.com");
        assertEquals(URI.create("http://example.com"), uri);
    }
}
