package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.*;
import java.lang.reflect.*;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withConverter_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * map from the target type to the registered converter (with its priority)
     */
    private final Map<Type, ConverterWithPriority> converters = new HashMap<>();

    /* --------------------------------------------------------------
     *  Helper dummy converters
     * -------------------------------------------------------------- */
    private static class DummyStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    private static class DummyIntegerConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    private static class DummyLongConverter implements Converter<Long> {
        @Override
        public Long convert(String value) {
            return Long.valueOf(value);
        }
    }

    private static class DummyBooleanConverterA implements Converter<Boolean> {
        @Override
        public Boolean convert(String value) {
            return Boolean.valueOf(value);
        }
    }

    private static class DummyBooleanConverterB implements Converter<Boolean> {
        @Override
        public Boolean convert(String value) {
            return Boolean.valueOf(value);
        }
    }

    private static class DummyDoubleConverterA implements Converter<Double> {
        @Override
        public Double convert(String value) {
            return Double.valueOf(value);
        }
    }

    private static class DummyDoubleConverterB implements Converter<Double> {
        @Override
        public Double convert(String value) {
            return Double.valueOf(value);
        }
    }

    private static class DummyFloatConverterA implements Converter<Float> {
        @Override
        public Float convert(String value) {
            return Float.valueOf(value);
        }
    }

    private static class DummyFloatConverterB implements Converter<Float> {
        @Override
        public Float convert(String value) {
            return Float.valueOf(value);
        }
    }

    private static class DummyShortConverter implements Converter<Short> {
        @Override
        public Short convert(String value) {
            return Short.valueOf(value);
        }
    }

    private static class DummyStringArrayConverter implements Converter<String[]> {
        @Override
        public String[] convert(String value) {
            return new String[]{value};
        }
    }

    private static class DummyListStringConverter implements Converter<List<String>> {
        @Override
        public List<String> convert(String value) {
            return Collections.singletonList(value);
        }
    }

    private static class DummyWildcardListConverter implements Converter<List<?>> {
        @Override
        public List<?> convert(String value) {
            return Collections.singletonList(value);
        }
    }

    private static class DummyIntArrayConverter implements Converter<int[]> {
        @Override
        public int[] convert(String value) {
            return new int[0];
        }
    }

    private static class DummyVoidConverter implements Converter<Void> {
        @Override
        public Void convert(String value) {
            return null;
        }
    }

    /* --------------------------------------------------------------
     *  TypeLiteral – utility to obtain generic {@link Type}
     * -------------------------------------------------------------- */
    private static abstract class TypeLiteral<T> {
        private final Type type;

        protected TypeLiteral() {
            Type superClass = getClass().getGenericSuperclass();
            this.type = ((ParameterizedType) superClass).getActualTypeArguments()[0];
        }

        Type getType() {
            return type;
        }
    }

    /**
     * Holds a converter together with its registration priority.
     */
    static final class ConverterWithPriority {
        // name must be exactly "priority" – the tests read it via reflection
        private final int priority;
        private final Converter<?> converter;

        ConverterWithPriority(int priority, Converter<?> converter) {
            this.priority = priority;
            this.converter = converter;
        }

        int getPriority() {
            return priority;
        }

        Converter<?> getConverter() {
            return converter;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance
        builder = new SmallRyeConfigBuilder();
    }

    /* --------------------------------------------------------------
     *  Null arguments validation
     * -------------------------------------------------------------- */
    private static Stream<Arguments> nullArgumentsProvider() {
        return Stream.of(
                Arguments.of(null, 100, new DummyStringConverter(), NullPointerException.class,
                        "type must not be null"),
                Arguments.of(String.class, 100, null, NullPointerException.class,
                        "converter must not be null"),
                Arguments.of(null, 100, null, NullPointerException.class,
                        "type must not be null"));
    }

    /* --------------------------------------------------------------
     *  Helper to read the (package‑private) priority field from
     *  SmallRyeConfigBuilder.ConverterWithPriority via reflection.
     * -------------------------------------------------------------- */
    private static int priorityOf(Object cwp) {
        try {
            Field f = cwp.getClass().getDeclaredField("priority");
            f.setAccessible(true);
            return f.getInt(cwp);
        } catch (Exception e) {
            throw new AssertionError("Unable to read priority field via reflection", e);
        }
    }

    // -----------------------------------------------------------------
    //  The actual test cases
    // -----------------------------------------------------------------

    @Test
    void withConverterAddsConverterAndReturnsSameBuilder() {
        // given
        Class<String> type = String.class;
        int priority = 200;
        @SuppressWarnings("unchecked")
        Converter<String> converter = mock(Converter.class);
        // when
        SmallRyeConfigBuilder returned = builder.withConverter(type, priority, converter);
        // then
        assertSame(builder, returned, "withConverter should return the same builder instance for fluent usage");
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = builder.getConverters();
        assertTrue(converters.containsKey(type), "The converters map should contain the provided type");
        SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(type);
        assertNotNull(stored, "The stored ConverterWithPriority must not be null");
        assertSame(converter, stored.getConverter(), "The stored converter should be the same instance that was supplied");
        assertEquals(priority, priorityOf(stored), "The stored priority should match the one supplied");
    }

    @Test
    void withConverterOverridesExistingConverterWhenSameTypeIsAddedAgain() {
        // given
        Class<Integer> type = Integer.class;
        int firstPriority = 100;
        int secondPriority = 300;
        @SuppressWarnings("unchecked")
        Converter<Integer> firstConverter = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Integer> secondConverter = mock(Converter.class);
        // first registration
        builder.withConverter(type, firstPriority, firstConverter);
        // second registration with a different priority and converter
        builder.withConverter(type, secondPriority, secondConverter);
        // when
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = builder.getConverters();
        SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(type);
        // then
        assertNotNull(stored, "Converter entry must still be present after overriding");
        assertSame(secondConverter, stored.getConverter(), "The later converter should replace the earlier one");
        assertEquals(secondPriority, priorityOf(stored), "The priority should be updated to the later value");
    }

    @ParameterizedTest(name = "[{index}] type={0}, priority={1}, converter={2}")
    @MethodSource("nullArgumentsProvider")
    void withConverter_nullArguments_throwsNPE(Class<?> type, int priority, Converter<?> converter,
                                              Class<? extends Throwable> expected, String message) {
        // Casts are required because the generic signature of withConverter expects matching
        // type parameters.
        assertThrows(expected,
                () -> builder.withConverter((Class) type, priority, (Converter) converter),
                message);
    }

    /* --------------------------------------------------------------
     *  Priority range validation
     * -------------------------------------------------------------- */
    @Test
    void withConverter_negativePriority_throwsIAE() {
        assertThrows(IllegalArgumentException.class,
                () -> builder.withConverter(Integer.class, -1, new DummyIntegerConverter()),
                "priority must be >= 0");
    }

    @Test
    void withConverter_zeroPriority_isAccepted() {
        SmallRyeConfigBuilder returned = builder.withConverter(Long.class, 0, new DummyLongConverter());
        assertSame(builder, returned);
        SmallRyeConfigBuilder.ConverterWithPriority stored = builder.getConverters().get(Long.class);
        assertNotNull(stored);
        assertEquals(0, priorityOf(stored));
        assertTrue(stored.getConverter() instanceof DummyLongConverter);
    }

    /* --------------------------------------------------------------
     *  Successful addition of a new converter
     * -------------------------------------------------------------- */
    @Test
    void withConverter_addsNewConverter_successfully() {
        SmallRyeConfigBuilder returned = builder.withConverter(String.class, 150, new DummyStringConverter());
        assertSame(builder, returned);
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        assertTrue(map.containsKey(String.class));
        SmallRyeConfigBuilder.ConverterWithPriority entry = map.get(String.class);
        assertEquals(150, priorityOf(entry));
        assertTrue(entry.getConverter() instanceof DummyStringConverter);
    }

    /* --------------------------------------------------------------
     *  Duplicate handling – higher priority overrides
     * -------------------------------------------------------------- */
    @Test
    void withConverter_higherPriorityOverridesPrevious() {
        builder.withConverter(Boolean.class, 100, new DummyBooleanConverterA());
        builder.withConverter(Boolean.class, 200, new DummyBooleanConverterB());
        SmallRyeConfigBuilder.ConverterWithPriority entry = builder.getConverters().get(Boolean.class);
        assertNotNull(entry);
        assertEquals(200, priorityOf(entry));
        assertTrue(entry.getConverter() instanceof DummyBooleanConverterB);
    }

    /* --------------------------------------------------------------
     *  Duplicate handling – lower priority ignored
     * -------------------------------------------------------------- */
    @Test
    void withConverter_lowerPriorityIsIgnored() {
        builder.withConverter(Double.class, 300, new DummyDoubleConverterA());
        builder.withConverter(Double.class, 100, new DummyDoubleConverterB());
        SmallRyeConfigBuilder.ConverterWithPriority entry = builder.getConverters().get(Double.class);
        assertNotNull(entry);
        assertEquals(300, priorityOf(entry));
        assertTrue(entry.getConverter() instanceof DummyDoubleConverterA);
    }

    /* --------------------------------------------------------------
     *  Duplicate handling – same priority replaces
     * -------------------------------------------------------------- */
    @Test
    void withConverter_samePriorityReplacesPrevious() {
        builder.withConverter(Float.class, 250, new DummyFloatConverterA());
        builder.withConverter(Float.class, 250, new DummyFloatConverterB());
        SmallRyeConfigBuilder.ConverterWithPriority entry = builder.getConverters().get(Float.class);
        assertNotNull(entry);
        assertEquals(250, priorityOf(entry));
        assertTrue(entry.getConverter() instanceof DummyFloatConverterB);
    }

    /* --------------------------------------------------------------
     *  Multiple converters addition
     * -------------------------------------------------------------- */
    @Test
    void withConverter_multipleDistinctConverters_coexist() {
        builder.withConverter(Integer.class, 100, new DummyIntegerConverter());
        builder.withConverter(String.class, 200, new DummyStringConverter());
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        assertEquals(2, map.size());
        assertTrue(map.containsKey(Integer.class));
        assertTrue(map.containsKey(String.class));
        assertEquals(100, priorityOf(map.get(Integer.class)));
        assertEquals(200, priorityOf(map.get(String.class)));
    }

    /* --------------------------------------------------------------
     *  Maximum priority handling
     * -------------------------------------------------------------- */
    @Test
    void withConverter_maxIntPriority_isStoredCorrectly() {
        builder.withConverter(Long.class, Integer.MAX_VALUE, new DummyLongConverter());
        SmallRyeConfigBuilder.ConverterWithPriority entry = builder.getConverters().get(Long.class);
        assertNotNull(entry);
        assertEquals(Integer.MAX_VALUE, priorityOf(entry));
    }

    /* --------------------------------------------------------------
     *  Array type handling
     * -------------------------------------------------------------- */
    @Test
    void withConverter_arrayType_isAccepted() {
        builder.withConverter(String[].class, 50, new DummyStringArrayConverter());
        SmallRyeConfigBuilder.ConverterWithPriority entry = builder.getConverters().get(String[].class);
        assertNotNull(entry);
        assertEquals(50, priorityOf(entry));
        assertTrue(entry.getConverter() instanceof DummyStringArrayConverter);
    }

    /* --------------------------------------------------------------
     *  Parameterized (generic) type handling
     * -------------------------------------------------------------- */
    @Test
    void withConverter_parameterizedType_isAccepted() {
        Type listStringType = new TypeLiteral<List<String>>() {
        }.getType();
        // use the package‑private static helper to register the converter
        SmallRyeConfigBuilder.addConverter(listStringType, new DummyListStringConverter(),
                builder.getConverters());
        SmallRyeConfigBuilder.ConverterWithPriority entry = builder.getConverters().get(listStringType);
        assertNotNull(entry);
        // the default priority used by addConverter is 0
        assertEquals(0, priorityOf(entry));
        assertTrue(entry.getConverter() instanceof DummyListStringConverter);
    }

    /* --------------------------------------------------------------
     *  Fluent chaining returns same instance and preserves earlier entries
     * -------------------------------------------------------------- */
    @Test
    void withConverter_fluentChaining_returnsSameBuilderAndPreservesPrevious() {
        SmallRyeConfigBuilder first = builder.withConverter(Boolean.class, 120, new DummyBooleanConverterA());
        assertSame(builder, first);
        SmallRyeConfigBuilder second = builder.withConverter(Double.class, 130, new DummyDoubleConverterA());
        assertSame(builder, second);
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        assertEquals(2, map.size());
        assertTrue(map.containsKey(Boolean.class));
        assertTrue(map.containsKey(Double.class));
    }

    /* --------------------------------------------------------------
     *  Adding converter does not affect unrelated entries
     * -------------------------------------------------------------- */
    @Test
    void withConverter_unrelatedEntriesRemainIntact() {
        builder.withConverter(Float.class, 250, new DummyFloatConverterA());
        assertEquals(1, builder.getConverters().size());
        builder.withConverter(Short.class, 260, new DummyShortConverter());
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        assertEquals(2, map.size());
        assertEquals(250, priorityOf(map.get(Float.class)));
        assertEquals(260, priorityOf(map.get(Short.class)));
    }

    /* --------------------------------------------------------------
     *  Primitive type validation
     * -------------------------------------------------------------- */
    @Test
    void withConverter_primitiveType_isRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> builder.withConverter(int.class, 100, new DummyIntegerConverter()),
                "primitive types are not supported as converter keys");
    }

    /* --------------------------------------------------------------
     *  Void type validation
     * -------------------------------------------------------------- */
    @Test
    void withConverter_voidType_isRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> builder.withConverter(void.class, 0, new DummyVoidConverter()),
                "void type is not a valid converter key");
    }

    /* --------------------------------------------------------------
     *  Wildcard generic type validation
     * -------------------------------------------------------------- */
    @Test
    void withConverter_wildcardGenericType_isRejected() {
        Type wildcardList = new TypeLiteral<List<?>>() {
        }.getType();
        assertThrows(IllegalArgumentException.class,
                () -> SmallRyeConfigBuilder.addConverter(wildcardList, new DummyWildcardListConverter(),
                        builder.getConverters()),
                "wildcard generic types are not allowed as converter keys");
    }

    /* --------------------------------------------------------------
     *  Array of primitive type validation
     * -------------------------------------------------------------- */
    @Test
    void withConverter_arrayOfPrimitive_isRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> builder.withConverter(int[].class, 75, new DummyIntArrayConverter()),
                "array of primitive types is not supported");
    }
}