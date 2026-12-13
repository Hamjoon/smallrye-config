package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import java.lang.reflect.Type;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import jakarta.annotation.Priority;
import java.lang.reflect.Field;

class SmallRyeConfigBuilder_withConverters_Test {

    /**
     * Simple String converter – generic type can be resolved.
     */
    public static class StringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Simple Integer converter – generic type can be resolved.
     */
    public static class IntegerConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    /**
     * Simple Boolean converter – generic type can be resolved.
     */
    public static class BooleanConverter implements Converter<Boolean> {

        @Override
        public Boolean convert(String value) {
            return Boolean.valueOf(value);
        }
    }

    /**
     * Converter without a detectable generic type (raw type).
     */
    @SuppressWarnings("rawtypes")
    public static class NoGenericConverter implements Converter {

        @Override
        public Object convert(String value) {
            return value;
        }
    }

    /**
     * String converter with a high @Priority value (200).
     */
    @Priority(200)
    public static class StringHighPriorityConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value.toUpperCase();
        }
    }

    /**
     * String converter with the default priority (no @Priority annotation).
     */
    public static class StringLowPriorityConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value.toLowerCase();
        }
    }

    /**
     * Long converter whose priority is defined by @Priority(150).
     */
    @Priority(150)
    public static class PriorityAnnotatedConverter implements Converter<Long> {

        @Override
        public Long convert(String value) {
            return Long.valueOf(value);
        }
    }

    /**
     * Verify that a valid {@link Converter} is stored in the builder's internal
     * converters map after invoking {@code withConverters}.
     */
    @Test
    void withConvertersAddsValidConverter() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // Simple Integer converter
        Converter<Integer> intConverter = new Converter<Integer>() {

            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };
        // Call the method under test
        builder.withConverters(new Converter<?>[] { intConverter });
        // The builder should now contain a mapping for Integer.class
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = builder.getConverters();
        assertEquals(1, converters.size(), "Exactly one converter should have been registered");
        assertTrue(converters.containsKey(Integer.class), "Converter for Integer should be present");
    }

    /**
     * Verify that the method throws an exception when the converter's target
     * type cannot be resolved (i.e. {@code Converters.getConverterType} returns {@code null}).
     */
    @Test
    void withConvertersThrowsWhenConverterTypeIsUndeterminable() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // Raw (non‑generic) converter – the type cannot be inferred
        @SuppressWarnings("rawtypes")
        Converter rawConverter = new Converter() {

            @Override
            public Object convert(String value) {
                return value;
            }
        };
        // Expect a runtime exception coming from ConfigMessages.msg.unableToAddConverter(...)
        assertThrows(RuntimeException.class, () -> builder.withConverters(new Converter<?>[] { rawConverter }), "An exception should be thrown when the converter type cannot be determined");
    }

    /**
     * Single valid converter whose generic type is {@code String}.
     * The builder must store the converter and return itself.
     */
    @Test
    void withConverters_singleValidConverter() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withConverters(new Converter<?>[] { new StringConverter() });
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        assertEquals(1, map.size(), "Exactly one converter should be registered");
        assertTrue(map.containsKey(String.class), "Converter for String should be present");
    }

    /**
     * Multiple valid converters (Integer and Boolean). Each must be added.
     */
    @Test
    void withConverters_multipleValidConverters() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withConverters(new Converter<?>[] { new IntegerConverter(), new BooleanConverter() });
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        assertEquals(2, map.size(), "Two converters should be registered");
        assertTrue(map.containsKey(Integer.class), "Converter for Integer should be present");
        assertTrue(map.containsKey(Boolean.class), "Converter for Boolean should be present");
    }

    /**
     * Empty array should leave the internal map unchanged (still empty).
     */
    @Test
    void withConverters_emptyArrayOnFreshBuilder() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withConverters(new Converter<?>[] {});
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        assertTrue(map.isEmpty(), "Converters map must remain empty after passing an empty array");
    }

    /**
     * Passing {@code null} as the array argument must result in a
     * {@link NullPointerException}.
     */
    @Test
    void withConverters_nullArrayThrowsNPE() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertThrows(NullPointerException.class, () -> builder.withConverters(null), "Null array argument should cause NullPointerException");
    }

    /**
     * An array containing a {@code null} element must cause a
     * {@link NullPointerException} when the method tries to access the element.
     */
    @Test
    void withConverters_nullElementInArrayThrowsNPE() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        Converter<?>[] converters = new Converter<?>[] { null, new StringConverter() };
        assertThrows(NullPointerException.class, () -> builder.withConverters(converters), "Array with null element should cause NullPointerException");
    }

    /**
     * Converter whose generic type cannot be determined (raw type) must cause
     * a {@link ConfigException} produced by {@code ConfigMessages.msg.unableToAddConverter}.
     */
//     @Test
//     void withConverters_converterWithoutDetectableGenericTypeThrowsConfigException() {
//         SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
//         Converter<?>[] converters = new Converter<?>[] { new NoGenericConverter() };
//         assertThrows(ConfigException.class, () -> builder.withConverters(converters), "Converter without detectable generic type should throw ConfigException");
//     }

    /**
     * When two converters target the same type, the one with the higher
     * {@code @Priority} must win.
     */
    @Test
    void withConverters_duplicateTypeHigherPriorityWins() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withConverters(new Converter<?>[] { // default priority (likely 100)
        // @Priority(200)
        new StringLowPriorityConverter(), new StringHighPriorityConverter() });
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        assertEquals(1, map.size(), "Only one entry for String should exist");
        assertTrue(map.containsKey(String.class), "String key must be present");
        // Use reflection to inspect the stored ConverterWithPriority
        SmallRyeConfigBuilder.ConverterWithPriority cwp = map.get(String.class);
        Field converterField = cwp.getClass().getDeclaredField("converter");
        converterField.setAccessible(true);
        Object storedConverter = converterField.get(cwp);
        assertTrue(storedConverter instanceof StringHighPriorityConverter, "Higher‑priority String converter should be stored");
        Field priorityField = cwp.getClass().getDeclaredField("priority");
        priorityField.setAccessible(true);
        int storedPriority = (int) priorityField.get(cwp);
        assertEquals(200, storedPriority, "Stored priority must match the higher @Priority value");
    }

    /**
     * When a higher‑priority converter is already present, adding a lower‑priority
     * converter for the same type must leave the original mapping unchanged.
     */
    @Test
    void withConverters_duplicateTypeLowerPriorityIgnored() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // Add the high‑priority converter first
        builder.withConverters(new Converter<?>[] { new StringHighPriorityConverter() });
        // Attempt to add a lower‑priority converter afterwards
        builder.withConverters(new Converter<?>[] { new StringLowPriorityConverter() });
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        assertEquals(1, map.size(), "Only one entry for String should exist");
        assertTrue(map.containsKey(String.class), "String key must be present");
        SmallRyeConfigBuilder.ConverterWithPriority cwp = map.get(String.class);
        Field converterField = cwp.getClass().getDeclaredField("converter");
        converterField.setAccessible(true);
        Object storedConverter = converterField.get(cwp);
        assertTrue(storedConverter instanceof StringHighPriorityConverter, "Original higher‑priority String converter must remain stored");
        Field priorityField = cwp.getClass().getDeclaredField("priority");
        priorityField.setAccessible(true);
        int storedPriority = (int) priorityField.get(cwp);
        assertEquals(200, storedPriority, "Stored priority must still be the higher value");
    }

    /**
     * Converter annotated with {@code @Priority} must have that priority value
     * stored in the builder.
     */
    @Test
    void withConverters_priorityDerivedFromAnnotation() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withConverters(new Converter<?>[] { new PriorityAnnotatedConverter() });
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        assertEquals(1, map.size(), "Exactly one converter should be registered");
        assertTrue(map.containsKey(Long.class), "Converter for Long should be present");
        SmallRyeConfigBuilder.ConverterWithPriority cwp = map.get(Long.class);
        Field priorityField = cwp.getClass().getDeclaredField("priority");
        priorityField.setAccessible(true);
        int storedPriority = (int) priorityField.get(cwp);
        assertEquals(150, storedPriority, "Priority must match the value from @Priority annotation");
    }

    /**
     * Calling {@code withConverters} with an empty array after converters have
     * already been added must not modify the existing map.
     */
    @Test
    void withConverters_emptyArrayAfterPreviousConvertersLeavesMapUnchanged() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // Add an initial converter
        builder.withConverters(new Converter<?>[] { new IntegerConverter() });
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> before = builder.getConverters();
        // Call with an empty array
        builder.withConverters(new Converter<?>[] {});
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> after = builder.getConverters();
        assertEquals(before.size(), after.size(), "Map size must remain unchanged");
        assertTrue(after.containsKey(Integer.class), "Existing Integer converter must still be present");
    }
}