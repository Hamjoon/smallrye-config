package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import jakarta.annotation.Priority;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class SmallRyeConfigBuilder_withConverters_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * A raw‑type converter (no generic type information). This triggers the
     * {@code unableToAddConverter} path because {@code Converters.getConverterType}
     * cannot determine the target type.
     */
    @SuppressWarnings("rawtypes")
    static class RawConverter implements Converter {

        // The Converter<T> interface defines {@code T convert(String value)}.
        // When using the raw type we must still implement the method with the
        // erased signature, i.e. {@code Object convert(String)}.
        @Override
        public Object convert(String value) {
            return value;
        }
    }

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

    static class BooleanConverter implements Converter<Boolean> {

        @Override
        public Boolean convert(String value) {
            return Boolean.valueOf(value);
        }
    }

    /**
     * Converter annotated with a positive priority.
     */
    @Priority(200)
    static class AnnotatedPriorityConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Converter annotated with a negative priority – should be rejected.
     */
    @Priority(-10)
    static class NegativePriorityConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Low‑priority String converter (priority = 100).
     */
    @Priority(100)
    static class LowPriorityStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * High‑priority String converter (priority = 300).
     */
    @Priority(300)
    static class HighPriorityStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Retrieves the {@code ConverterWithPriority} stored for a given {@code Type}
     * and returns its priority via reflection.
     */
    private int getStoredPriority(Type type) throws Exception {
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        SmallRyeConfigBuilder.ConverterWithPriority cwp = map.get(type);
        assertNotNull(cwp, "ConverterWithPriority should be present for type " + type);
        Field priorityField = cwp.getClass().getDeclaredField("priority");
        priorityField.setAccessible(true);
        return (int) priorityField.get(cwp);
    }

    /**
     * Returns the stored {@code Converter} instance for a given {@code Type}
     * (again via reflection).
     */
    private Converter<?> getStoredConverter(Type type) throws Exception {
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        SmallRyeConfigBuilder.ConverterWithPriority cwp = map.get(type);
        assertNotNull(cwp, "ConverterWithPriority should be present for type " + type);
        Field converterField = cwp.getClass().getDeclaredField("converter");
        converterField.setAccessible(true);
        //noinspection unchecked
        return (Converter<?>) converterField.get(cwp);
    }

    static Stream<Arguments> validMultipleConvertersProvider() {
        return Stream.of(Arguments.of(new Converter<?>[] { new IntegerConverter(), new BooleanConverter() }, List.of(Integer.class, Boolean.class)), Arguments.of(new Converter<?>[] { new StringConverter(), new IntegerConverter(), new BooleanConverter() }, List.of(String.class, Integer.class, Boolean.class)));
    }

//     @Test
//     void withConvertersAddsConverterSuccessfully() {
//         // given
//         Converter<?>[] converters = new Converter<?>[] { new StringConverter() };
//         // when
//         SmallRyeConfigBuilder returned = builder.withConverters(converters);
//         // then
//         assertSame(builder, returned, "withConverters should return the same builder instance");
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
//         assertTrue(map.containsKey(String.class), "Converter map should contain entry for String.class");
//         // The stored converter should be the same instance we supplied
//         assertEquals(StringConverter.class, getStoredConverter(String.class).getClass(), "Stored converter should be of type StringConverter");
//     }

    @Test
    void withConvertersThrowsWhenConverterTypeCannotBeDetermined() {
        // given
        Converter<?>[] converters = new Converter<?>[] { new RawConverter() };
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> builder.withConverters(converters), "Expected an exception when converter type cannot be resolved");
        // The exact exception type is implementation‑specific, but the message should contain
        // the class name of the offending converter.
        assertTrue(thrown.getMessage().contains(RawConverter.class.getName()), "Exception message should reference the problematic converter class");
    }

    /**
     * Single, well‑behaved converter.
     */
    @Test
    void withConvertersAddsSingleConverterSuccessfully() throws Exception {
        Converter<?>[] converters = new Converter<?>[] { new StringConverter() };
        SmallRyeConfigBuilder returned = builder.withConverters(converters);
        assertSame(builder, returned, "Method must return the builder itself for fluent API");
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        assertTrue(map.containsKey(String.class), "Map must contain an entry for String.class");
        assertEquals(StringConverter.class, getStoredConverter(String.class).getClass(), "Stored converter instance must be the supplied StringConverter");
    }

    /**
     * Multiple valid converters – each should be added with its derived priority.
     */
    @ParameterizedTest
    @MethodSource("validMultipleConvertersProvider")
    void withConvertersAddsMultipleValidConverters(Converter<?>[] converters, List<Type> expectedTypes) throws Exception {
        SmallRyeConfigBuilder returned = builder.withConverters(converters);
        assertSame(builder, returned);
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        for (Type t : expectedTypes) {
            assertTrue(map.containsKey(t), "Map should contain converter for type " + t);
        }
        // sanity check – map size must equal number of distinct types
        assertEquals(new HashSet<>(expectedTypes).size(), map.size(), "Map size must match number of distinct target types");
    }

    /**
     * Empty array – no converters should be added, but the builder is still returned.
     */
    @Test
    void withConvertersEmptyArrayIsNoOp() {
        Converter<?>[] converters = new Converter<?>[] {};
        SmallRyeConfigBuilder returned = builder.withConverters(converters);
        assertSame(builder, returned);
        assertTrue(builder.getConverters().isEmpty(), "Converter map must stay empty for empty input");
    }

    /**
     * Passing {@code null} as the array must result in NPE and leave the builder untouched.
     */
    @Test
    void withConvertersNullArrayThrowsNPE() {
        assertThrows(NullPointerException.class, () -> builder.withConverters(null), "Null array should cause NullPointerException");
        assertTrue(builder.getConverters().isEmpty(), "Builder state must remain unchanged after NPE");
    }

    /**
     * Array containing a {@code null} element – NPE should be thrown and no converters added.
     */
    @Test
    void withConvertersArrayWithNullElementThrowsNPE() {
        Converter<?>[] converters = new Converter<?>[] { null };
        assertThrows(NullPointerException.class, () -> builder.withConverters(converters), "Null element should cause NullPointerException");
        assertTrue(builder.getConverters().isEmpty(), "No converters must be added when a null element is present");
    }

    /**
     * Mixed array (valid + null) – the method should abort on the null element and not retain earlier additions.
     */
    @Test
    void withConvertersMixedValidAndNullThrowsNPEAndLeavesBuilderClean() {
        Converter<?>[] converters = new Converter<?>[] { new StringConverter(), null, new IntegerConverter() };
        assertThrows(NullPointerException.class, () -> builder.withConverters(converters), "Encountering null should abort processing");
        assertTrue(builder.getConverters().isEmpty(), "Builder must not retain any converters after failure");
    }

    /**
     * Converter whose generic type cannot be resolved – should raise the configured IllegalArgumentException.
     */
    @Test
    void withConvertersUnresolvableConverterThrowsException() {
        Converter<?>[] converters = new Converter<?>[] { new RawConverter() };
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> builder.withConverters(converters), "Unresolvable converter must cause an exception");
        assertTrue(thrown.getMessage().contains(RawConverter.class.getName()), "Exception message should reference the offending converter class");
        assertTrue(builder.getConverters().isEmpty(), "Builder state must stay untouched after exception");
    }

    /**
     * Two converters for the same type – the later (higher‑priority) one must win.
     */
    @Test
    void withConvertersDuplicateTypeHigherPriorityWins() throws Exception {
        Converter<?>[] converters = new Converter<?>[] { new LowPriorityStringConverter(), new HighPriorityStringConverter() };
        builder.withConverters(converters);
        // Only one entry for String.class must exist
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        assertEquals(1, map.size(), "Duplicate type should result in a single map entry");
        assertEquals(HighPriorityStringConverter.class, getStoredConverter(String.class).getClass(), "Higher‑priority converter should replace the lower‑priority one");
        assertEquals(300, getStoredPriority(String.class), "Stored priority must be that of the high‑priority converter");
    }

    /**
     * Converter annotated with @Priority – the stored priority must match the annotation value.
     */
    @Test
    void withConvertersAnnotatedPriorityIsRespected() throws Exception {
        Converter<?>[] converters = new Converter<?>[] { new AnnotatedPriorityConverter() };
        builder.withConverters(converters);
        assertEquals(AnnotatedPriorityConverter.class, getStoredConverter(String.class).getClass(), "Converter should be stored correctly");
        assertEquals(200, getStoredPriority(String.class), "Priority extracted from @Priority annotation must be used");
    }

    /**
     * Converter annotated with a negative priority – builder must reject it with IllegalArgumentException.
     */
    @Test
    void withConvertersNegativePriorityThrowsException() {
        Converter<?>[] converters = new Converter<?>[] { new NegativePriorityConverter() };
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> builder.withConverters(converters), "Negative priority must cause IllegalArgumentException");
        assertTrue(thrown.getMessage().contains("-10"), "Exception message should contain the invalid priority value");
        assertTrue(builder.getConverters().isEmpty(), "Builder must remain unchanged after invalid priority");
    }
}