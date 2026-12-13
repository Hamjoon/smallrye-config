package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.lang.reflect.Type;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsSource;
import org.junit.jupiter.params.provider.ArgumentsProvider;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.junit.jupiter.api.Assertions.*;

import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link SmallRyeConfigBuilder#withConverter(Class, int, Converter)}.
 */
@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withConverter_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Simple holder that couples a {@link Converter} with its registration priority.
     */
    public static final class ConverterWithPriority {

        final Converter<?> converter;

        final int priority;

        ConverterWithPriority(Converter<?> converter, int priority) {
            this.converter = converter;
            this.priority = priority;
        }
    }

    /**
     * Utility class that provides the built‑in String converter used by the tests.
     */
    static class Converters {

        /**
         * Simple identity converter for {@link String}.
         */
        public static final Converter<String> STRING_CONVERTER = value -> value;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test case.
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Helper that extracts a private field value via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Provides a stream of valid arguments:
     * <ul>
     *   <li>Integer converter with priority 100</li>
     *   <li>String built‑in converter with priority 0</li>
     *   <li>Short converter with priority 0 (boundary)</li>
     *   <li>Byte converter with priority {@link Integer#MAX_VALUE}</li>
     *   <li>Primitive int converter</li>
     *   <li>String array converter</li>
     * </ul>
     */
    private static Stream<Arguments> validConverterProvider() {
        // Integer converter (custom)
        Converter<Integer> intConv = value -> Integer.valueOf(value);
        // Short converter (custom)
        Converter<Short> shortConv = value -> Short.valueOf(value);
        // Byte converter (custom)
        Converter<Byte> byteConv = value -> Byte.valueOf(value);
        // Primitive int converter (custom, works on Integer.class key)
        Converter<Integer> primIntConv = value -> Integer.valueOf(value);
        // String[] converter (custom)
        Converter<String[]> arrayConv = value -> value.split(",");

        return Stream.of(
                arguments(Integer.class, 100, intConv),
                arguments(String.class, 0, Converters.STRING_CONVERTER),
                arguments(Short.class, 0, shortConv),
                arguments(Byte.class, Integer.MAX_VALUE, byteConv),
                arguments(int.class, 10, primIntConv),
                arguments(String[].class, 20, arrayConv));
    }

    @Test
    void withConverter_shouldAddConverterWithGivenPriority_andReturnBuilder() {
        // given
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = mock(Converter.class);
        int expectedPriority = 250;
        // when
        SmallRyeConfigBuilder returned = builder.withConverter(String.class, expectedPriority, mockConverter);
        // then
        // the method must be fluent
        assertSame(builder, returned, "withConverter should return the same builder instance");
        // the internal converters map must contain the entry
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = builder.getConverters();
        assertTrue(converters.containsKey(String.class), "Converter map should contain the String.class key");
        Object wrapper = converters.get(String.class);
        assertNotNull(wrapper, "ConverterWithPriority wrapper must not be null");
        // verify stored priority
        int actualPriority = (int) getPrivateField(wrapper, "priority");
        assertEquals(expectedPriority, actualPriority, "Stored priority must match the supplied one");
        // verify stored converter instance
        @SuppressWarnings("unchecked")
        Converter<String> storedConverter = (Converter<String>) getPrivateField(wrapper, "converter");
        assertSame(mockConverter, storedConverter, "Stored converter must be the same instance that was supplied");
    }

    @Test
    void withConverter_multipleCalls_shouldReplaceExistingConverterForSameType() {
        // given
        @SuppressWarnings("unchecked")
        Converter<String> firstConverter = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<String> secondConverter = mock(Converter.class);
        int firstPriority = 100;
        int secondPriority = 300;
        // when – first registration
        builder.withConverter(String.class, firstPriority, firstConverter);
        // and – second registration for the same type
        builder.withConverter(String.class, secondPriority, secondConverter);
        // then
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = builder.getConverters();
        assertEquals(1, converters.size(), "Only one entry should exist for the same type");
        Object wrapper = converters.get(String.class);
        assertNotNull(wrapper, "Wrapper must not be null after replacement");
        int actualPriority = (int) getPrivateField(wrapper, "priority");
        assertEquals(secondPriority, actualPriority, "Priority should be updated to the last supplied value");
        @SuppressWarnings("unchecked")
        Converter<String> storedConverter = (Converter<String>) getPrivateField(wrapper, "converter");
        assertSame(secondConverter, storedConverter, "Converter should be replaced by the last supplied instance");
    }

    @ParameterizedTest(name = "[{index}] type={0}, priority={1}")
    @MethodSource("validConverterProvider")
    void withConverter_validInputs_shouldStoreConverter(Class<?> type, int priority, Converter<?> converter) {
        // when
        @SuppressWarnings({ "unchecked", "rawtypes" })
        SmallRyeConfigBuilder returned = builder.withConverter((Class) type, priority, (Converter) converter);
        // then – fluent return
        assertSame(builder, returned, "withConverter must return the same builder instance");
        // and – map contains the correct entry
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        assertTrue(map.containsKey(type), () -> "Converter map should contain key: " + type.getName());
        Object wrapper = map.get(type);
        assertNotNull(wrapper, "Wrapper object must not be null");
        int storedPriority = (int) getPrivateField(wrapper, "priority");
        assertEquals(priority, storedPriority, "Stored priority must match supplied value");
        @SuppressWarnings("unchecked")
        Converter<Object> storedConverter = (Converter<Object>) getPrivateField(wrapper, "converter");
        assertSame(converter, storedConverter, "Stored converter instance must be the one supplied");
    }

    @Test
    void withConverter_nullType_shouldThrowIllegalArgumentException() {
        @SuppressWarnings("unchecked")
        Converter<String> conv = mock(Converter.class);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> builder.withConverter(null, 10, conv));
        assertTrue(ex.getMessage().toLowerCase().contains("type"), "Exception message should mention 'type'");
    }

    @Test
    void withConverter_nullConverter_shouldThrowIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> builder.withConverter(Boolean.class, 5, null));
        assertTrue(ex.getMessage().toLowerCase().contains("converter"), "Exception message should mention 'converter'");
    }

    @Test
    void withConverter_negativePriority_shouldThrowIllegalArgumentException() {
        @SuppressWarnings("unchecked")
        Converter<Long> conv = mock(Converter.class);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> builder.withConverter(Long.class, -1, conv));
        assertTrue(ex.getMessage().toLowerCase().contains("priority"), "Exception message should mention 'priority'");
    }

    @Test
    void withConverter_voidType_shouldThrowIllegalArgumentException() {
        @SuppressWarnings("unchecked")
        Converter<Void> conv = mock(Converter.class);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> builder.withConverter(void.class, 0, conv));
        assertTrue(ex.getMessage().toLowerCase().contains("void"), "Exception message should mention 'void'");
    }

    @Test
    void withConverter_duplicateType_shouldReplacePreviousEntry() {
        // first registration
        Converter<Double> first = value -> Double.valueOf(value);
        builder.withConverter(Double.class, 50, first);
        // second registration – different priority and converter
        Converter<Double> second = value -> Double.parseDouble(value) * 2;
        builder.withConverter(Double.class, 150, second);
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        assertEquals(1, map.size(), "Only one entry should exist for Double.class after replacement");
        Object wrapper = map.get(Double.class);
        assertNotNull(wrapper, "Wrapper must be present after replacement");
        int storedPriority = (int) getPrivateField(wrapper, "priority");
        assertEquals(150, storedPriority, "Priority must be updated to the last supplied value");
        @SuppressWarnings("unchecked")
        Converter<Double> storedConverter = (Converter<Double>) getPrivateField(wrapper, "converter");
        assertSame(second, storedConverter, "Converter must be replaced by the most recent instance");
    }

    @Test
    void withConverter_chainingMultipleCalls_shouldReturnSameBuilderEachTime() {
        Converter<Character> charConv = value -> value.charAt(0);
        Converter<Float> floatConv = value -> Float.valueOf(value);
        // chain three calls
        SmallRyeConfigBuilder chained = builder
                .withConverter(Character.class, 30, charConv)
                .withConverter(Float.class, 40, floatConv)
                .withConverter(String.class, 0, Converters.STRING_CONVERTER);
        assertSame(builder, chained, "Chained calls must return the original builder instance");
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        assertEquals(3, map.size(), "All three converters should be present in the map");
        // verify one of them (Character) as a spot‑check
        Object wrapper = map.get(Character.class);
        assertNotNull(wrapper, "Character converter wrapper must exist");
        assertSame(charConv, getPrivateField(wrapper, "converter"));
    }
}