package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Type;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Constructor;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addConverter_2_Test {

    /* -------------------------------------------------
     *  Helper dummy converters – they only carry a name
     *  so that we can recognise which instance was stored.
     * ------------------------------------------------- */
    static class DummyStringConverter implements Converter<String> {

        final String name;

        DummyStringConverter(String name) {
            this.name = name;
        }

        @Override
        public String convert(String value) {
            return value;
        }

        @Override
        public String toString() {
            return "DummyStringConverter(\"" + name + "\")";
        }
    }

    static class DummyIntegerConverter implements Converter<Integer> {

        final String name;

        DummyIntegerConverter(String name) {
            this.name = name;
        }

        @Override
        public Integer convert(String value) {
            return null;
        }

        @Override
        public String toString() {
            return "DummyIntegerConverter(\"" + name + "\")";
        }
    }

    static class DummyBooleanConverter implements Converter<Boolean> {

        final String name;

        DummyBooleanConverter(String name) {
            this.name = name;
        }

        @Override
        public Boolean convert(String value) {
            return null;
        }

        @Override
        public String toString() {
            return "DummyBooleanConverter(\"" + name + "\")";
        }
    }

    static class DummyLongConverter implements Converter<Long> {

        final String name;

        DummyLongConverter(String name) {
            this.name = name;
        }

        @Override
        public Long convert(String value) {
            return null;
        }

        @Override
        public String toString() {
            return "DummyLongConverter(\"" + name + "\")";
        }
    }

    static class DummyFloatConverter implements Converter<Float> {

        final String name;

        DummyFloatConverter(String name) {
            this.name = name;
        }

        @Override
        public Float convert(String value) {
            return null;
        }

        @Override
        public String toString() {
            return "DummyFloatConverter(\"" + name + "\")";
        }
    }

    static class DummyShortConverter implements Converter<Short> {

        final String name;

        DummyShortConverter(String name) {
            this.name = name;
        }

        @Override
        public Short convert(String value) {
            return null;
        }

        @Override
        public String toString() {
            return "DummyShortConverter(\"" + name + "\")";
        }
    }

    static class DummyByteConverter implements Converter<Byte> {

        final String name;

        DummyByteConverter(String name) {
            this.name = name;
        }

        @Override
        public Byte convert(String value) {
            return null;
        }

        @Override
        public String toString() {
            return "DummyByteConverter(\"" + name + "\")";
        }
    }

    static class DummyCharConverter implements Converter<Character> {

        final String name;

        DummyCharConverter(String name) {
            this.name = name;
        }

        @Override
        public Character convert(String value) {
            return null;
        }

        @Override
        public String toString() {
            return "DummyCharConverter(\"" + name + "\")";
        }
    }

    /* -------------------------------------------------
     *  Reflection helper to read the private 'priority' field
     * ------------------------------------------------- */
    private static int getPriority(SmallRyeConfigBuilder.ConverterWithPriority cwp) throws Exception {
        Field f = SmallRyeConfigBuilder.ConverterWithPriority.class.getDeclaredField("priority");
        f.setAccessible(true);
        return (int) f.get(cwp);
    }

    /* -------------------------------------------------
     *  Parameterized test covering many simple scenarios
     * ------------------------------------------------- */
    private static Stream<Arguments> simpleScenarios() {
        return Stream.of(// type, priority, converter, pre‑populated map entry (type, converter), expectedReplace, description
        Arguments.of(String.class, 100, new DummyStringConverter("A"), null, true, "Map contains one entry for java.lang.String with converter DummyStringConverter('A') and priority 100"), Arguments.of(Integer.class, 200, new DummyIntegerConverter("B"), new AbstractMap.SimpleEntry<>(Integer.class, new DummyIntegerConverter("A")), true, "Map entry for java.lang.Integer is replaced with converter DummyIntegerConverter('B') and priority 200"), // Boolean: existing priority = 100, new priority = 150 → higher, should replace
        Arguments.of(Boolean.class, 150, new DummyBooleanConverter("C"), new AbstractMap.SimpleEntry<>(Boolean.class, new DummyBooleanConverter("D")), true, "Map entry for java.lang.Boolean is replaced with converter DummyBooleanConverter('C') and priority 150"), // Long: existing priority = 300 (higher), new priority = 50 (lower) → should NOT replace
        Arguments.of(Long.class, 50, new DummyLongConverter("E"), new AbstractMap.SimpleEntry<>(Long.class, new DummyLongConverter("F")), false, "Map entry for java.lang.Long remains unchanged (converter DummyLongConverter('F'), priority 300)"));
    }

    /* -------------------------------------------------
     *  Helper to instantiate the private ConverterWithPriority
     * ------------------------------------------------- */
    private static SmallRyeConfigBuilder.ConverterWithPriority createCWP(Converter<?> converter, int priority) {
        try {
            Constructor<?> ctor = SmallRyeConfigBuilder.ConverterWithPriority.class.getDeclaredConstructor(Converter.class, int.class);
            ctor.setAccessible(true);
            return (SmallRyeConfigBuilder.ConverterWithPriority) ctor.newInstance(converter, priority);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void addConverter_whenMapIsEmpty_shouldAddEntry() {
        // given
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
        @SuppressWarnings("unchecked")
        Converter<String> converter = mock(Converter.class);
        int priority = 100;
        // when
        SmallRyeConfigBuilder.addConverter(String.class, priority, converter, converters);
        // then
        assertEquals(1, converters.size(), "Map should contain exactly one entry");
        SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(String.class);
        assertNotNull(stored, "Stored ConverterWithPriority must not be null");
        assertSame(converter, stored.getConverter(), "Stored converter should be the one that was added");
    }

    @Test
    void addConverter_whenHigherPriorityProvided_shouldReplaceExisting() {
        // given
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
        @SuppressWarnings("unchecked")
        Converter<String> lowPriorityConverter = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<String> highPriorityConverter = mock(Converter.class);
        int lowPriority = 100;
        int highPriority = 200;
        // first add low‑priority converter
        SmallRyeConfigBuilder.addConverter(String.class, lowPriority, lowPriorityConverter, converters);
        assertSame(lowPriorityConverter, converters.get(String.class).getConverter(), "Initial low‑priority converter should be stored");
        // when: add a higher‑priority converter for the same type
        SmallRyeConfigBuilder.addConverter(String.class, highPriority, highPriorityConverter, converters);
        // then
        assertEquals(1, converters.size(), "Map should still contain only one entry");
        SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(String.class);
        assertSame(highPriorityConverter, stored.getConverter(), "Higher‑priority converter should have replaced the previous one");
    }

    @Test
    void addConverter_whenLowerPriorityProvided_shouldNotReplaceExisting() {
        // given
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
        @SuppressWarnings("unchecked")
        Converter<String> highPriorityConverter = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<String> lowPriorityConverter = mock(Converter.class);
        int highPriority = 300;
        int lowPriority = 100;
        // first add high‑priority converter
        SmallRyeConfigBuilder.addConverter(String.class, highPriority, highPriorityConverter, converters);
        assertSame(highPriorityConverter, converters.get(String.class).getConverter(), "Initial high‑priority converter should be stored");
        // when: attempt to add a lower‑priority converter for the same type
        SmallRyeConfigBuilder.addConverter(String.class, lowPriority, lowPriorityConverter, converters);
        // then
        assertEquals(1, converters.size(), "Map should still contain only one entry");
        SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(String.class);
        assertSame(highPriorityConverter, stored.getConverter(), "Lower‑priority converter must not replace the existing one");
    }

    @Test
    void addConverter_nullMap_throwsNullPointerException() {
        Converter<String> converter = new DummyStringConverter("X");
        assertThrows(NullPointerException.class, () -> SmallRyeConfigBuilder.addConverter(String.class, 10, converter, null), "Passing a null map should result in NPE");
    }

    @Test
    void addConverter_nullConverter_isAcceptedWhenPriorityConditionMet() {
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
        SmallRyeConfigBuilder.addConverter(Double.class, 5, null, converters);
        assertEquals(1, converters.size(), "Map should contain one entry");
        SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(Double.class);
        assertNull(stored.getConverter(), "Stored converter should be null");
        assertDoesNotThrow(() -> assertEquals(5, getPriority(stored)));
    }

    @Test
    void addConverter_nullType_isAcceptedAndStoredAsNullKey() {
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
        Converter<String> converter = new DummyStringConverter("Z");
        SmallRyeConfigBuilder.addConverter(null, 42, converter, converters);
        assertEquals(1, converters.size(), "Map should contain one entry with null key");
        SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(null);
        assertNotNull(stored, "Entry for null key must exist");
        assertSame(converter, stored.getConverter(), "Converter should be stored under null key");
        assertDoesNotThrow(() -> assertEquals(42, getPriority(stored)));
    }

    @Test
    void addConverter_zeroPriority_isAddedWhenMapEmpty() throws Exception {
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
        Converter<Float> converter = new DummyFloatConverter("A");
        SmallRyeConfigBuilder.addConverter(Float.class, 0, converter, converters);
        assertEquals(1, converters.size());
        SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(Float.class);
        assertSame(converter, stored.getConverter());
        assertEquals(0, getPriority(stored));
    }

    @Test
    void addConverter_equalPriority_doesNotReplaceExisting() throws Exception {
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
        Converter<Float> first = new DummyFloatConverter("A");
        Converter<Float> second = new DummyFloatConverter("B");
        SmallRyeConfigBuilder.addConverter(Float.class, 0, first, converters);
        SmallRyeConfigBuilder.addConverter(Float.class, 0, second, converters);
        assertEquals(1, converters.size());
        SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(Float.class);
        assertSame(first, stored.getConverter(), "Existing converter with equal priority must stay");
        assertEquals(0, getPriority(stored));
    }

    @Test
    void addConverter_negativeHigherPriorityReplaces() throws Exception {
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
        // lower (more negative) priority first
        Converter<Short> low = new DummyShortConverter("D");
        Converter<Short> high = new DummyShortConverter("C");
        SmallRyeConfigBuilder.addConverter(Short.class, -20, low, converters);
        SmallRyeConfigBuilder.addConverter(Short.class, -10, high, converters);
        assertEquals(1, converters.size());
        SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(Short.class);
        assertSame(high, stored.getConverter());
        assertEquals(-10, getPriority(stored));
    }

    @Test
    void addConverter_negativeLowerPriorityDoesNotReplace() throws Exception {
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
        Converter<Byte> high = new DummyByteConverter("F");
        Converter<Byte> low = new DummyByteConverter("E");
        SmallRyeConfigBuilder.addConverter(Byte.class, -10, high, converters);
        SmallRyeConfigBuilder.addConverter(Byte.class, -30, low, converters);
        assertEquals(1, converters.size());
        SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(Byte.class);
        assertSame(high, stored.getConverter());
        assertEquals(-10, getPriority(stored));
    }

    @Test
    void addConverter_sequentialHigherPriorityReplaces() throws Exception {
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
        Converter<Character> first = new DummyCharConverter("G");
        Converter<Character> second = new DummyCharConverter("H");
        // first addition with priority 5
        SmallRyeConfigBuilder.addConverter(Character.class, 5, first, converters);
        assertEquals(1, converters.size());
        SmallRyeConfigBuilder.ConverterWithPriority stored1 = converters.get(Character.class);
        assertSame(first, stored1.getConverter());
        assertEquals(5, getPriority(stored1));
        // second addition with higher priority 10
        SmallRyeConfigBuilder.addConverter(Character.class, 10, second, converters);
        assertEquals(1, converters.size());
        SmallRyeConfigBuilder.ConverterWithPriority stored2 = converters.get(Character.class);
        assertSame(second, stored2.getConverter());
        assertEquals(10, getPriority(stored2));
    }

    @Test
    void addConverter_sequentialLowerPriorityKeepsExisting() throws Exception {
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
        Converter<Character> high = new DummyCharConverter("H");
        Converter<Character> low = new DummyCharConverter("I");
        // start with higher priority entry
        SmallRyeConfigBuilder.addConverter(Character.class, 10, high, converters);
        // attempt to add lower priority
        SmallRyeConfigBuilder.addConverter(Character.class, 5, low, converters);
        assertEquals(1, converters.size());
        SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(Character.class);
        assertSame(high, stored.getConverter(), "Existing higher‑priority converter must remain");
        assertEquals(10, getPriority(stored));
    }

    @Test
    void addConverter_unmodifiableMap_putThrowsUnsupportedOperationException() {
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> unmod = Collections.unmodifiableMap(new HashMap<>());
        Converter<String> converter = new DummyStringConverter("X");
        assertThrows(UnsupportedOperationException.class, () -> SmallRyeConfigBuilder.addConverter(String.class, 10, converter, unmod));
    }

    @Test
    void addConverter_unmodifiableMap_replaceThrowsUnsupportedOperationException() {
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> base = new HashMap<>();
        // pre‑populate with lower priority entry using reflection helper
        base.put(Boolean.class, createCWP(new DummyBooleanConverter("Old"), 100));
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> unmod = Collections.unmodifiableMap(base);
        Converter<Boolean> newConv = new DummyBooleanConverter("Z");
        assertThrows(UnsupportedOperationException.class, () -> SmallRyeConfigBuilder.addConverter(Boolean.class, 200, newConv, unmod));
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("simpleScenarios")
    void addConverter_parameterizedScenarios(Type type, int priority, Converter<?> converter, AbstractMap.SimpleEntry<Type, Converter<?>> preEntry, boolean expectReplace, String description) throws Exception {
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = new HashMap<>();
        // Determine the priority of a pre‑existing entry (if any)
        int prePriority = 0;
        if (preEntry != null) {
            prePriority = (type == Long.class) ? 300 : 100;
            map.put(preEntry.getKey(), createCWP(preEntry.getValue(), prePriority));
        }
        SmallRyeConfigBuilder.addConverter(type, priority, converter, map);
        assertEquals(1, map.size(), "Exactly one entry must be present after operation");
        SmallRyeConfigBuilder.ConverterWithPriority stored = map.get(type);
        assertNotNull(stored, "Stored entry must not be null");
        if (expectReplace) {
            // New converter should have replaced the old one and its priority must be the new one
            assertSame(converter, stored.getConverter(), "Expected the new converter to replace the old one");
            assertEquals(priority, getPriority(stored));
        } else {
            // Old converter should stay; its priority must be whatever was previously stored
            if (preEntry != null) {
                assertSame(preEntry.getValue(), stored.getConverter(), "Expected the old converter to stay unchanged");
                assertEquals(prePriority, getPriority(stored));
            } else {
                // No previous entry – the new one is stored
                assertSame(converter, stored.getConverter(), "When no previous entry existed, the new converter must be stored");
                assertEquals(priority, getPriority(stored));
            }
        }
    }
}
