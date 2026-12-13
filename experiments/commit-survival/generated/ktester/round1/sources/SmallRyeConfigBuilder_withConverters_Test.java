package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Type;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.Converter;
import java.lang.reflect.Field;
// Import the inner class used in the tests
import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withConverters_Test {

    private SmallRyeConfigBuilder builder;

    static class StringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    static class IntegerConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    /**
     * Raw (non‑generic) converter – resolves to {@code null} type.
     */
    @SuppressWarnings("rawtypes")
    static class RawConverter implements Converter {

        @Override
        public Object convert(String value) {
            return value;
        }
    }

    @Priority(100)
    static class LowPriorityStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    @Priority(200)
    static class HighPriorityStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    @Priority(250)
    static class AnnotatedPriorityConverter implements Converter<Boolean> {

        @Override
        public Boolean convert(String value) {
            return Boolean.valueOf(value);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    private static Object getWrappedConverter(Object converterWithPriority) throws Exception {
        Field f = converterWithPriority.getClass().getDeclaredField("converter");
        f.setAccessible(true);
        return f.get(converterWithPriority);
    }

    private static int getPriority(Object converterWithPriority) throws Exception {
        Field f = converterWithPriority.getClass().getDeclaredField("priority");
        f.setAccessible(true);
        return (int) f.get(converterWithPriority);
    }

    @Test
    void withConvertersAddsConverterWhenTypeIsDetectable() {
        // Arrange
        Converter<?>[] converters = new Converter<?>[] { new StringConverter() };
        // Mock the static utility method that extracts the target type from a converter
        try (MockedStatic<Converters> mockedConverters = mockStatic(Converters.class)) {
            mockedConverters.when(() -> Converters.getConverterType(StringConverter.class)).thenReturn(String.class);
            // Act
            builder.withConverters(converters);
        }
        // Assert
        Map<Type, ConverterWithPriority> internalMap = builder.getConverters();
        assertTrue(internalMap.containsKey(String.class), "The converters map should contain an entry for java.lang.String");
        assertEquals(1, internalMap.size(), "Exactly one converter should have been registered");
    }

    @Test
    void withConvertersThrowsWhenConverterTypeCannotBeResolved() {
        // Arrange
        Converter<?>[] converters = new Converter<?>[] { new StringConverter() };
        try (MockedStatic<Converters> mockedConverters = mockStatic(Converters.class)) {
            mockedConverters.when(() -> Converters.getConverterType(StringConverter.class)).thenReturn(// Simulate inability to determine the type
            null);
            // Act & Assert
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> builder.withConverters(converters), "Expected an exception when the converter type cannot be resolved");
            assertNotNull(thrown.getMessage(), "The exception should contain a message describing the failure");
        }
    }

    @Test
    void withConvertersEmptyArrayLeavesMapUnchanged() {
        Converter<?>[] converters = new Converter<?>[0];
        // No need to mock Converters because loop body is never executed
        SmallRyeConfigBuilder returned = builder.withConverters(converters);
        assertSame(builder, returned, "Method should return the same builder instance");
        assertTrue(builder.getConverters().isEmpty(), "Converters map must stay empty");
    }

    @Test
    void withConvertersThrowsWhenArrayIsNull() {
        Converter<?>[] converters = null;
        assertThrows(NullPointerException.class, () -> builder.withConverters(converters), "Passing null array must result in NullPointerException");
    }

    @Test
    void withConvertersThrowsWhenArrayContainsNullElement() {
        Converter<?>[] converters = new Converter<?>[] { null };
        assertThrows(NullPointerException.class, () -> builder.withConverters(converters), "Array containing null element must cause NullPointerException");
    }

    @Test
    void withConvertersAddsIntegerConverter() {
        Converter<?>[] converters = new Converter<?>[] { new IntegerConverter() };
        try (MockedStatic<Converters> mocked = mockStatic(Converters.class)) {
            mocked.when(() -> Converters.getConverterType(IntegerConverter.class)).thenReturn(Integer.class);
            builder.withConverters(converters);
        }
        Map<Type, ConverterWithPriority> map = builder.getConverters();
        assertTrue(map.containsKey(Integer.class), "Map must contain entry for java.lang.Integer");
        assertEquals(1, map.size(), "Only the Integer converter should be present");
    }

    @Test
    void withConvertersKeepsHigherPriorityWhenDuplicatesExist() throws Exception {
        Converter<?>[] converters = new Converter<?>[] { new LowPriorityStringConverter(), new HighPriorityStringConverter() };
        try (MockedStatic<Converters> mocked = mockStatic(Converters.class)) {
            mocked.when(() -> Converters.getConverterType(LowPriorityStringConverter.class)).thenReturn(String.class);
            mocked.when(() -> Converters.getConverterType(HighPriorityStringConverter.class)).thenReturn(String.class);
            builder.withConverters(converters);
        }
        Map<Type, ConverterWithPriority> map = builder.getConverters();
        assertEquals(1, map.size(), "Only one entry for String should remain");
        ConverterWithPriority cwp = map.get(String.class);
        assertNotNull(cwp, "ConverterWithPriority must be present for String");
        Object wrapped = getWrappedConverter(cwp);
        assertTrue(wrapped instanceof HighPriorityStringConverter, "High‑priority converter must be stored");
        assertEquals(200, getPriority(cwp), "Stored priority must be the higher one (200)");
    }

    @Test
    void withConvertersRespectsAnnotatedPriority() throws Exception {
        Converter<?>[] converters = new Converter<?>[] { new AnnotatedPriorityConverter() };
        try (MockedStatic<Converters> mocked = mockStatic(Converters.class)) {
            mocked.when(() -> Converters.getConverterType(AnnotatedPriorityConverter.class)).thenReturn(Boolean.class);
            builder.withConverters(converters);
        }
        Map<Type, ConverterWithPriority> map = builder.getConverters();
        assertTrue(map.containsKey(Boolean.class), "Map must contain entry for java.lang.Boolean");
        ConverterWithPriority cwp = map.get(Boolean.class);
        assertNotNull(cwp, "ConverterWithPriority must be present for Boolean");
        Object wrapped = getWrappedConverter(cwp);
        assertTrue(wrapped instanceof AnnotatedPriorityConverter, "Stored converter must be the supplied instance");
        assertEquals(250, getPriority(cwp), "Priority must match @Priority value (250)");
    }
}
