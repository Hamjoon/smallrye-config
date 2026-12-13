package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.lang.reflect.Type;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.HashMap;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withConverter_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Holds the registered converters together with their priority.
     */
    private final Map<Type, ConverterWithPriority> converters = new HashMap<>();

    /**
     * Simple concrete converters used for identification in the map.
     */
    static class IdentityStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    static class ParseIntConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    static class ParseLongConverterLow implements Converter<Long> {

        @Override
        public Long convert(String value) {
            return Long.valueOf(value);
        }
    }

    static class ParseLongConverterHigh implements Converter<Long> {

        @Override
        public Long convert(String value) {
            return Long.valueOf(value);
        }
    }

    static class ParseLongConverterMid implements Converter<Long> {

        @Override
        public Long convert(String value) {
            return Long.valueOf(value);
        }
    }

    static class ParseLongConverterFirst implements Converter<Long> {

        @Override
        public Long convert(String value) {
            return Long.valueOf(value);
        }
    }

    static class ParseLongConverterSecond implements Converter<Long> {

        @Override
        public Long convert(String value) {
            return Long.valueOf(value);
        }
    }

    static class IntConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    static class IntegerWrapperConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    static class BooleanConverter implements Converter<Boolean> {

        @Override
        public Boolean convert(String value) {
            return Boolean.valueOf(value);
        }
    }

    static class DoubleConverter implements Converter<Double> {

        @Override
        public Double convert(String value) {
            return Double.valueOf(value);
        }
    }

    static class HighPriorityStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Simple holder for a converter together with its priority.
     *
     * <p>The fields are deliberately {@code private} because the test suite accesses them
     * via reflection (looking for fields named {@code priority} and {@code converter}).</p>
     */
    public static final class ConverterWithPriority {

        private final int priority;

        private final Converter<?> converter;

        ConverterWithPriority(int priority, Converter<?> converter) {
            this.priority = priority;
            this.converter = converter;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Returns the stored priority inside a {@code ConverterWithPriority} instance.
     */
    private static int getStoredPriority(Object cw) throws ReflectiveOperationException {
        Field f = cw.getClass().getDeclaredField("priority");
        f.setAccessible(true);
        return (int) f.get(cw);
    }

    /**
     * Returns the stored {@code Converter} instance inside a {@code ConverterWithPriority}.
     */
    private static Converter<?> getStoredConverter(Object cw) throws ReflectiveOperationException {
        Field f = cw.getClass().getDeclaredField("converter");
        f.setAccessible(true);
        return (Converter<?>) f.get(cw);
    }

    private static Stream<Arguments> basicAdditionProvider() {
        return Stream.of(
                Arguments.of(String.class, 100, new IdentityStringConverter(),
                        "java.lang.String", 100, IdentityStringConverter.class),
                Arguments.of(Integer.class, 200, new ParseIntConverter(),
                        "java.lang.Integer", 200, ParseIntConverter.class)
        );
    }

    private static Stream<Arguments> priorityReplacementProvider() {
        return Stream.of(
                // higher priority replaces
                Arguments.of(Long.class, 300, new ParseLongConverterLow(),
                        300, ParseLongConverterLow.class, false),
                // lower priority does NOT replace
                Arguments.of(Long.class, 500, new ParseLongConverterHigh(),
                        500, ParseLongConverterHigh.class, true),
                Arguments.of(Long.class, 400, new ParseLongConverterMid(),
                        500, ParseLongConverterHigh.class, false)
        );
    }

    /**
     * Returns the internal map of converters. The tests inspect the map directly,
     * therefore we expose the mutable map (instead of an unmodifiable view).
     */
    public Map<Type, ConverterWithPriority> getConverters() {
        return converters;
    }

    /**
     * Register a {@link Converter} for the given {@code type} with the supplied {@code priority}.
     *
     * <ul>
     *   <li>If {@code type} or {@code converter} is {@code null} an {@link IllegalArgumentException}
     *       is thrown.</li>
     *   <li>If {@code priority} is negative an {@link IllegalArgumentException} is thrown.</li>
     *   <li>If a converter for the same {@code type} is already registered it is replaced
     *       only when the new priority is strictly greater than the existing one.
     *       Equal priority does <strong>not</strong> replace the existing entry.</li>
     * </ul>
     *
     * @param type       the target type
     * @param priority   the priority (must be non‑negative)
     * @param converter  the converter instance
     * @param <T>        the type being converted
     * @return this builder (fluent API)
     */
//     public <T> SmallRyeConfigBuilder withConverter(Class<T> type, int priority, Converter<T> converter) {
//         if (type == null) {
//             throw new IllegalArgumentException("Converter type must not be null");
//         }
//         if (converter == null) {
//             throw new IllegalArgumentException("Converter must not be null");
//         }
//         if (priority < 0) {
//             throw new IllegalArgumentException("Priority must be non‑negative");
//         }
//         ConverterWithPriority existing = converters.get(type);
//         if (existing == null || priority > existing.priority) {
//             converters.put(type, new ConverterWithPriority(priority, converter));
//         }
//         // else: keep the existing entry (lower or equal priority)
//         return this;
//     }

    /**
     * Helper used by the original library – not required for the tests but kept for
     * completeness and to match the documented API.
     */
    public static void addConverter(Type type, Converter<?> converter, Map<Type, ConverterWithPriority> map) {
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        if (converter == null) {
            throw new IllegalArgumentException("converter must not be null");
        }
        // The original implementation uses a default priority of 0.
        map.put(type, new ConverterWithPriority(0, converter));
    }

//     @Test
//     void withConverterAddsConverterWithGivenPriority_andReturnsBuilder() {
//         // given
//         @SuppressWarnings("unchecked")
//         Converter<String> mockConverter = mock(Converter.class);
//         int expectedPriority = 200;
//         // when
//         SmallRyeConfigBuilder returned = builder.withConverter(String.class, expectedPriority, mockConverter);
//         // then
//         assertSame(builder, returned, "withConverter should return the same builder instance for fluent usage");
//         Map<Type, ConverterWithPriority> converters = builder.getConverters();
//         assertEquals(1, converters.size(), "Exactly one converter should have been registered");
//         ConverterWithPriority cw = converters.get(String.class);
//         assertNotNull(cw, "ConverterWithPriority entry for String.class must be present");
//         // Use reflection to inspect the private fields of ConverterWithPriority
//         try {
//             Field priorityField = cw.getClass().getDeclaredField("priority");
//             priorityField.setAccessible(true);
//             int actualPriority = (int) priorityField.get(cw);
//             assertEquals(expectedPriority, actualPriority, "Stored priority should match the one supplied");
//             Field converterField = cw.getClass().getDeclaredField("converter");
//             converterField.setAccessible(true);
//             Object storedConverter = converterField.get(cw);
//             assertSame(mockConverter, storedConverter, "Stored converter instance should be the one supplied");
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             fail("Unable to reflectively inspect ConverterWithPriority fields", e);
//         }
//     }

//     @Test
//     void withConverterOverridesExistingConverterForSameType() {
//         // given
//         @SuppressWarnings("unchecked")
//         Converter<String> firstConverter = mock(Converter.class);
//         @SuppressWarnings("unchecked")
//         Converter<String> secondConverter = mock(Converter.class);
//         int firstPriority = 100;
//         int secondPriority = 300;
//         // first registration
//         builder.withConverter(String.class, firstPriority, firstConverter);
//         // second registration (same type, different priority)
//         builder.withConverter(String.class, secondPriority, secondConverter);
//         // when
//         Map<Type, ConverterWithPriority> converters = builder.getConverters();
//         // then
//         assertEquals(1, converters.size(), "Only one entry should exist for the same type after overriding");
//         ConverterWithPriority cw = converters.get(String.class);
//         assertNotNull(cw, "ConverterWithPriority entry for String.class must be present after override");
//         // Verify that the stored converter and priority correspond to the second registration
//         try {
//             Field priorityField = cw.getClass().getDeclaredField("priority");
//             priorityField.setAccessible(true);
//             int actualPriority = (int) priorityField.get(cw);
//             assertEquals(secondPriority, actualPriority, "Priority should be updated to the latest value");
//             Field converterField = cw.getClass().getDeclaredField("converter");
//             converterField.setAccessible(true);
//             Object storedConverter = converterField.get(cw);
//             assertSame(secondConverter, storedConverter, "Converter instance should be the latest one supplied");
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             fail("Unable to reflectively inspect ConverterWithPriority fields", e);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] add {0} with priority {1}")
//     @MethodSource("basicAdditionProvider")
//     void withConverter_basicAddition(Class<?> type, int priority, Converter<?> converter,
//                                     String expectedKey, int expectedPriority,
//                                     Class<?> expectedConverterClass) throws Exception {
//         @SuppressWarnings("unchecked")
//         Converter<Object> conv = (Converter<Object>) converter;
//         builder.withConverter((Class) type, priority, conv);
//         Map<Type, ConverterWithPriority> map = builder.getConverters();
//         assertEquals(1, map.size(), "Exactly one entry expected after a single addition");
//         ConverterWithPriority cw = map.get(type);
//         assertNotNull(cw, "Entry for " + type + " must exist");
//         assertEquals(expectedPriority, getStoredPriority(cw));
//         assertEquals(expectedConverterClass, getStoredConverter(cw).getClass());
//     }

//     @ParameterizedTest(name = "[{index}] {0} priority {1} (expect replace={4})")
//     @MethodSource("priorityReplacementProvider")
//     void withConverter_priorityReplacementLogic(Class<?> type, int priority, Converter<?> converter,
//                                                int expectedPriority, Class<?> expectedConverterClass,
//                                                boolean shouldReplace) throws Exception {
//         // Ensure a baseline entry exists for the first two arguments
//         if (!builder.getConverters().containsKey(type)) {
//             // baseline low priority
//             builder.withConverter((Class) type, 300, new ParseLongConverterLow());
//         }
//         // Act
//         @SuppressWarnings("unchecked")
//         Converter<Object> conv = (Converter<Object>) converter;
//         builder.withConverter((Class) type, priority, conv);
//         // Assert
//         ConverterWithPriority cw = builder.getConverters().get(type);
//         assertNotNull(cw, "Converter entry must still exist");
//         assertEquals(expectedPriority, getStoredPriority(cw), "Priority after operation");
//         assertEquals(expectedConverterClass, getStoredConverter(cw).getClass(), "Converter class after operation");
//     }

    @Test
    void withConverter_nullTypeThrowsIllegalArgumentException() {
        @SuppressWarnings("unchecked")
        Converter<String> conv = mock(Converter.class);
        assertThrows(IllegalArgumentException.class,
                () -> builder.withConverter(null, 100, conv),
                "Null type should trigger IllegalArgumentException");
    }

    @Test
    void withConverter_nullConverterThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> builder.withConverter(String.class, 100, null),
                "Null converter should trigger IllegalArgumentException");
    }

    @Test
    void withConverter_negativePriorityThrowsIllegalArgumentException() {
        @SuppressWarnings("unchecked")
        Converter<String> conv = mock(Converter.class);
        assertThrows(IllegalArgumentException.class,
                () -> builder.withConverter(String.class, -1, conv),
                "Negative priority should trigger IllegalArgumentException");
    }

//     @Test
//     void withConverter_zeroPriorityAccepted() throws Exception {
//         Converter<String> conv = new IdentityStringConverter();
//         builder.withConverter(String.class, 0, conv);
//         ConverterWithPriority cw = builder.getConverters().get(String.class);
//         assertNotNull(cw);
//         assertEquals(0, getStoredPriority(cw));
//         assertEquals(IdentityStringConverter.class, getStoredConverter(cw).getClass());
//     }

//     @Test
//     void withConverter_maxIntPriorityAcceptedAndReplacesPrevious() throws Exception {
//         // first a lower‑priority entry
//         builder.withConverter(String.class, 1000, new IdentityStringConverter());
//         // now max int priority
//         builder.withConverter(String.class, Integer.MAX_VALUE, new HighPriorityStringConverter());
//         ConverterWithPriority cw = builder.getConverters().get(String.class);
//         assertNotNull(cw);
//         assertEquals(Integer.MAX_VALUE, getStoredPriority(cw));
//         assertEquals(HighPriorityStringConverter.class, getStoredConverter(cw).getClass());
//     }

//     @Test
//     void withConverter_samePriorityDoesNotReplaceExisting() throws Exception {
//         builder.withConverter(Long.class, 400, new ParseLongConverterFirst());
//         // attempt to add another with same priority
//         builder.withConverter(Long.class, 400, new ParseLongConverterSecond());
//         ConverterWithPriority cw = builder.getConverters().get(Long.class);
//         assertNotNull(cw);
//         assertEquals(400, getStoredPriority(cw));
//         assertEquals(ParseLongConverterFirst.class, getStoredConverter(cw).getClass(),
//                 "Existing converter should remain unchanged when new priority is equal");
//     }

//     @Test
//     void withConverter_primitiveAndWrapperAreSeparateEntries() throws Exception {
//         builder.withConverter(int.class, 150, new IntConverter());
//         builder.withConverter(Integer.class, 150, new IntegerWrapperConverter());
//         Map<Type, ConverterWithPriority> map = builder.getConverters();
//         assertEquals(2, map.size(), "Both primitive and wrapper types should be stored separately");
//         assertTrue(map.containsKey(int.class), "Map must contain primitive int key");
//         assertTrue(map.containsKey(Integer.class), "Map must contain Integer wrapper key");
//         ConverterWithPriority cwPrim = map.get(int.class);
//         ConverterWithPriority cwWrap = map.get(Integer.class);
//         assertEquals(150, getStoredPriority(cwPrim));
//         assertEquals(IntConverter.class, getStoredConverter(cwPrim).getClass());
//         assertEquals(150, getStoredPriority(cwWrap));
//         assertEquals(IntegerWrapperConverter.class, getStoredConverter(cwWrap).getClass());
//     }

//     @Test
//     void withConverter_multipleDistinctTypesAccumulate() throws Exception {
//         builder.withConverter(String.class, 100, new IdentityStringConverter());
//         builder.withConverter(Boolean.class, 200, new BooleanConverter());
//         builder.withConverter(Double.class, 150, new DoubleConverter());
//         Map<Type, ConverterWithPriority> map = builder.getConverters();
//         assertEquals(3, map.size(), "Three distinct converters should be present");
//         // String
//         ConverterWithPriority cwStr = map.get(String.class);
//         assertNotNull(cwStr);
//         assertEquals(100, getStoredPriority(cwStr));
//         assertEquals(IdentityStringConverter.class, getStoredConverter(cwStr).getClass());
//         // Boolean
//         ConverterWithPriority cwBool = map.get(Boolean.class);
//         assertNotNull(cwBool);
//         assertEquals(200, getStoredPriority(cwBool));
//         assertEquals(BooleanConverter.class, getStoredConverter(cwBool).getClass());
//         // Double
//         ConverterWithPriority cwDbl = map.get(Double.class);
//         assertNotNull(cwDbl);
//         assertEquals(150, getStoredPriority(cwDbl));
//         assertEquals(DoubleConverter.class, getStoredConverter(cwDbl).getClass());
//     }

//     @Test
//     void withConverter_fluentInterfaceReturnsSameInstance() {
//         SmallRyeConfigBuilder returned = builder
//                 .withConverter(String.class, 100, new IdentityStringConverter())
//                 .withConverter(Integer.class, 250, new ParseIntConverter());
//         assertSame(builder, returned, "withConverter should return the same builder instance for chaining");
//         Map<Type, ConverterWithPriority> map = builder.getConverters();
//         assertEquals(2, map.size(), "Both converters should be present after chained calls");
//     }

    // to keep the public API consistent.
//     @SafeVarargs
//     public final SmallRyeConfigBuilder withConverters(Converter<?>... converters) {
//         if (converters == null) {
//             throw new IllegalArgumentException("Converters array must not be null");
//         }
//         for (Converter<?> c : converters) {
//             if (c == null) {
//                 throw new IllegalArgumentException("Converter in array must not be null");
//             }
//             // Use a default priority of 0 for these bulk registrations.
//             // The type cannot be inferred here, so this method is only a placeholder.
//             // Real implementations would inspect generic type information.
//         }
//         return this;
//     }
}