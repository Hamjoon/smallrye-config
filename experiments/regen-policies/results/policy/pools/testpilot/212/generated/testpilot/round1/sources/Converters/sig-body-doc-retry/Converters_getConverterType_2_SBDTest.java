package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Type;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.TypeVariable;

/**
 * Tests for {@link Converters#getConverterType(Class)}.
 */
public class Converters_getConverterType_2_SBDTest {

    // A simple, correctly‑parameterised converter
    static class StringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // A converter that does not implement the Converter interface at all
    static class NotAConverter {
    }

    // A generic converter that leaves the type argument as a type variable
    static class GenericConverter<T> implements Converter<T> {
        @Override
        public T convert(String value) {
            return null;
        }
    }

    // A concrete subclass of the generic converter – the type argument becomes a concrete class
    static class IntegerConverter extends GenericConverter<Integer> {
    }

    @Test
    public void testGetConverterType() {
        // 1. Valid concrete converter – should return the concrete target type (String.class)
        Type stringType = Converters.getConverterType(StringConverter.class);
        assertNotNull("Converter type for StringConverter must not be null", stringType);
        assertEquals("Converter type for StringConverter should be String.class", String.class, stringType);

        // 2. Class that does not implement Converter – should return null
        assertNull("Non‑converter class should yield null", Converters.getConverterType(NotAConverter.class));

        // 3. Object.class is a special case that also returns null
        assertNull("Object.class should yield null", Converters.getConverterType(Object.class));

        // 4. Generic converter – the returned type should be a TypeVariable (the type parameter T)
        Type genericType = Converters.getConverterType(GenericConverter.class);
        assertNotNull("GenericConverter should return a Type", genericType);
        assertTrue("Returned type should be a TypeVariable", genericType instanceof TypeVariable);
        assertEquals("TypeVariable name should be 'T'", "T", ((TypeVariable<?>) genericType).getName());

        // 5. Subclass of generic converter – should resolve to the concrete type Integer
        Type integerType = Converters.getConverterType(IntegerConverter.class);
        assertNotNull("IntegerConverter should return a Type", integerType);
        assertEquals("Converter type for IntegerConverter should be Integer.class", Integer.class, integerType);
    }
}
