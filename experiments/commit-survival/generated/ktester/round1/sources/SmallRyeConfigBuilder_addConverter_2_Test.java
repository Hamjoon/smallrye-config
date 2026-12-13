package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addConverter_2_Test {

    /**
     * Simple dummy converter that always returns {@code null}. Used only for
     * readability when a concrete instance is preferred over a Mockito mock.
     */
    static class DummyConverter<T> implements Converter<T> {

        @Override
        public T convert(String value) {
            return null;
        }
    }

    /**
     * Verify that a converter is added when the map does not contain an entry for the given type.
     */
    @Test
    void testAddWhenNoExisting() {
        // given
        Type type = String.class;
        @SuppressWarnings("unchecked")
        Converter<String> converter = mock(Converter.class);
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
        // when
        SmallRyeConfigBuilder.addConverter(type, 100, converter, converters);
        // then
        assertEquals(1, converters.size(), "Map should contain exactly one entry");
        SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(type);
        assertNotNull(stored, "Stored entry must not be null");
        assertSame(converter, stored.getConverter(), "Stored converter must be the one that was added");
    }

    /**
     * Verify that a converter with a higher priority replaces an existing one.
     */
    @Test
    void testReplaceWithHigherPriority() {
        // given
        Type type = Integer.class;
        @SuppressWarnings("unchecked")
        Converter<Integer> lowPriorityConverter = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Integer> highPriorityConverter = mock(Converter.class);
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
        // add low‑priority converter first
        SmallRyeConfigBuilder.addConverter(type, 10, lowPriorityConverter, converters);
        assertSame(lowPriorityConverter, converters.get(type).getConverter(), "Initial converter should be the low‑priority one");
        // when – add a higher‑priority converter
        SmallRyeConfigBuilder.addConverter(type, 20, highPriorityConverter, converters);
        // then – the stored converter must be the high‑priority one
        assertEquals(1, converters.size(), "Map should still contain exactly one entry");
        assertSame(highPriorityConverter, converters.get(type).getConverter(), "Converter with higher priority should replace the previous one");
    }

    /**
     * Verify that a converter with a lower or equal priority does NOT replace an existing one.
     */
    @Test
    void testDoNotReplaceWithLowerOrEqualPriority() {
        // given
        Type type = Double.class;
        @SuppressWarnings("unchecked")
        Converter<Double> firstConverter = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Double> secondConverter = mock(Converter.class);
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
        // add first converter with priority 30
        SmallRyeConfigBuilder.addConverter(type, 30, firstConverter, converters);
        assertSame(firstConverter, converters.get(type).getConverter(), "First converter should be stored");
        // when – attempt to add a converter with lower priority
        SmallRyeConfigBuilder.addConverter(type, 20, secondConverter, converters);
        // then – the original converter must remain unchanged
        assertSame(firstConverter, converters.get(type).getConverter(), "Converter with lower priority must not replace the existing one");
        // when – attempt to add a converter with equal priority
        SmallRyeConfigBuilder.addConverter(type, 30, secondConverter, converters);
        // then – the original converter must still be unchanged
        assertSame(firstConverter, converters.get(type).getConverter(), "Converter with equal priority must not replace the existing one");
    }

    /**
     * Adding a converter for a new type must not affect existing entries for other types.
     */
    @Test
    void testAddNewTypeKeepsExistingEntries() {
        // given
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
        // existing entry for String.class
        @SuppressWarnings("unchecked")
        Converter<String> stringConverter = mock(Converter.class);
        SmallRyeConfigBuilder.addConverter(String.class, 10, stringConverter, converters);
        // when – add a converter for List.class (a completely different type)
        @SuppressWarnings("unchecked")
        Converter<java.util.List> listConverter = mock(Converter.class);
        SmallRyeConfigBuilder.addConverter(java.util.List.class, 0, listConverter, converters);
        // then – both entries must be present and unchanged
        assertEquals(2, converters.size(), "Map must contain two distinct entries");
        assertSame(stringConverter, converters.get(String.class).getConverter(), "Original String entry must stay unchanged");
        assertSame(listConverter, converters.get(java.util.List.class).getConverter(), "New List entry must be added");
    }

    /**
     * The method does not validate the converter argument; a {@code null} converter should still be stored.
     */
    @Test
    void testNullConverterIsStored() {
        // given
        Type type = Double.class;
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
        // when – add a null converter with a negative priority (still the highest for this type)
        SmallRyeConfigBuilder.addConverter(type, -10, null, converters);
        // then – the map contains the entry with a null converter
        assertEquals(1, converters.size(), "Map should contain one entry");
        SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(type);
        assertNotNull(stored, "Stored wrapper must not be null");
        assertNull(stored.getConverter(), "Converter should be null as supplied");
    }

    /**
     * When the converters map argument is {@code null}, a {@link NullPointerException} is expected.
     */
    @Test
    void testNullMapThrowsNPE() {
        // given
        Type type = String.class;
        @SuppressWarnings("unchecked")
        Converter<String> converter = mock(Converter.class);
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = null;
        // when / then
        assertThrows(NullPointerException.class, () -> SmallRyeConfigBuilder.addConverter(type, 10, converter, converters), "Calling addConverter with a null map must throw NullPointerException");
    }

    /**
     * If the supplied converters map is immutable, the {@code put} operation throws
     * {@link UnsupportedOperationException}.
     */
    @Test
    void testImmutableMapThrowsUnsupportedOperationException() {
        // given
        Type type = Integer.class;
        @SuppressWarnings("unchecked")
        Converter<Integer> converter = mock(Converter.class);
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> immutableMap = Collections.unmodifiableMap(new HashMap<>());
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> SmallRyeConfigBuilder.addConverter(type, 20, converter, immutableMap), "Calling addConverter on an unmodifiable map must throw UnsupportedOperationException");
    }

    /**
     * Even when the {@code type} argument is {@code null}, the method still attempts to put a new entry
     * into the immutable map, resulting in {@link UnsupportedOperationException}.
     */
    @Test
    void testNullTypeWithImmutableMapThrowsUnsupportedOperationException() {
        // given
        Type type = null;
        @SuppressWarnings("unchecked")
        Converter<Object> converter = mock(Converter.class);
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> immutableMap = Collections.unmodifiableMap(new HashMap<>());
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> SmallRyeConfigBuilder.addConverter(type, 30, converter, immutableMap), "Even with a null type, putting into an immutable map should throw UnsupportedOperationException");
    }
}
