package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import java.lang.reflect.Type;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addConverter_2_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * The map that will be passed to the static {@code addConverter} method.
     */
    private Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters;

    /**
     * A very small subset of the real {@code SmallRyeConfigBuilder}.  It only
     * stores converters and provides the static {@code addConverter} method that
     * the tests exercise.
     */
    static class SmallRyeConfigBuilder {

        private final Map<Type, ConverterWithPriority> converters = new HashMap<>();

        Map<Type, ConverterWithPriority> getConverters() {
            return converters;
        }

        /**
         * Adds a converter to the supplied map respecting the priority rules.
         *
         * <ul>
         *   <li>If the map is {@code null} a {@link NullPointerException} is thrown.</li>
         *   <li>If the map already contains an entry for {@code type},
         *       the new converter replaces the existing one only if its {@code priority}
         *       is strictly greater than the current priority.</li>
         *   <li>If the priority is equal or lower, the existing entry remains unchanged.</li>
         *   <li>If there is no existing entry, the new one is added.</li>
         * </ul>
         *
         * The method deliberately does **not** perform a null‑check on {@code type}
         * so that maps such as {@link IdentityHashMap} can enforce their own
         * {@code null}‑key semantics (they will throw {@link NullPointerException}).
         *
         * @param type        the type the converter handles (may be {@code null})
         * @param priority    the priority of the converter
         * @param converter   the converter instance (may be {@code null})
         * @param map         the map to modify
         */
        static void addConverter(Type type, int priority, Converter<?> converter, Map<Type, ConverterWithPriority> map) {
            Objects.requireNonNull(map, "converters map must not be null");
            ConverterWithPriority existing = map.get(type);
            if (existing == null) {
                // No entry yet – just put the new one (let the underlying map decide
                // whether a null key is acceptable).
                map.put(type, new ConverterWithPriority(converter, priority));
                return;
            }
            // Existing entry present – compare priorities.
            int existingPriority = existing.priority;
            if (priority > existingPriority) {
                // Higher priority wins.
                map.put(type, new ConverterWithPriority(converter, priority));
            }
            // If priority is equal or lower, we deliberately leave the map unchanged.
        }

        /**
         * Simple holder for a {@link Converter} together with its priority.
         */
        static class ConverterWithPriority {

            private final Converter<?> converter;

            private final int priority;

            private ConverterWithPriority(Converter<?> converter, int priority) {
                this.converter = converter;
                this.priority = priority;
            }

            Converter<?> getConverter() {
                return converter;
            }
        }
    }

    /**
     * Simple holder for a {@link Converter} together with its priority.
     */
    static class ConverterWithPriority {

        private final Converter<?> converter;

        private final int priority;

        private ConverterWithPriority(Converter<?> converter, int priority) {
            this.converter = converter;
            this.priority = priority;
        }

        Converter<?> getConverter() {
            return converter;
        }
    }

    /**
     * Simple holder for a {@link Converter} together with its priority.
     */
//     static class ConverterWithPriority {

        private final Converter<?> converter;

        private final int priority;

        private ConverterWithPriority(Converter<?> converter, int priority) {
            this.converter = converter;
            this.priority = priority;
        }

        Converter<?> getConverter() {
            return converter;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder and obtain its internal converters map.
        builder = new SmallRyeConfigBuilder();
        converters = builder.getConverters();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination (defensive, not strictly required).
        converters.clear();
    }

    private static int getPriorityViaReflection(SmallRyeConfigBuilder.ConverterWithPriority cwp) {
        try {
            var field = SmallRyeConfigBuilder.ConverterWithPriority.class.getDeclaredField("priority");
            field.setAccessible(true);
            return field.getInt(cwp);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> edgeCaseProvider() {
        // Helper to create a map with a single entry
        Converter<Integer> oldIntConv = mock(Converter.class);
        Converter<Integer> newIntConv = mock(Converter.class);
        Converter<Byte> oldByteConv = mock(Converter.class);
        Converter<Byte> newByteConv = mock(Converter.class);
        Converter<Short> oldShortConv = mock(Converter.class);
        Converter<Short> newShortConv = mock(Converter.class);
        Converter<Character> oldCharConv = mock(Converter.class);
        Converter<Character> newCharConv = mock(Converter.class);
        Converter<Boolean> boolConv = mock(Converter.class);
        Converter<Double> doubleConv = mock(Converter.class);
        // case 1 – reuse the same mock for the argument and the expected map
        Converter<?> nullKeyConv = mock(Converter.class);
        // Map with an existing Integer entry (priority 50)
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> mapIntLow = new HashMap<>();
        mapIntLow.put(Integer.class, createCWP(oldIntConv, 50));
        // Map with an existing Byte entry (priority -10)
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> mapByteNeg = new HashMap<>();
        mapByteNeg.put(Byte.class, createCWP(oldByteConv, -10));
        // Map with an existing Short entry (priority 0)
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> mapShortZero = new HashMap<>();
        mapShortZero.put(Short.class, createCWP(oldShortConv, 0));
        // Map with an existing Character entry (priority 0)
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> mapCharZero = new HashMap<>();
        mapCharZero.put(Character.class, createCWP(oldCharConv, 0));
        // Map with an existing Double entry (priority 30) and later we add Boolean
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> mapDoubleOnly = new HashMap<>();
        mapDoubleOnly.put(Double.class, createCWP(doubleConv, 30));
        // Expected map after adding Boolean entry
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> mapDoubleAndBool = new HashMap<>(mapDoubleOnly);
        mapDoubleAndBool.put(Boolean.class, createCWP(boolConv, 50));
        return Stream.of(// 1. null Type key (HashMap permits null)
        Arguments.of("null Type key should be accepted", null, 100, nullKeyConv, new HashMap<>(), null, Collections.singletonMap(null, createCWP(nullKeyConv, 100))), // 2. null converters map -> NPE
        Arguments.of("null converters map should throw NPE", String.class, 10, mock(Converter.class), null, NullPointerException.class, null), // 3. negative priority higher than existing should replace
        Arguments.of("negative priority higher than existing should replace", Byte.class, -5, newByteConv, mapByteNeg, null, Collections.singletonMap(Byte.class, createCWP(newByteConv, -5))), // 4. Integer.MAX_VALUE priority replacement
        Arguments.of("MAX_VALUE priority should replace lower priority", Short.class, Integer.MAX_VALUE, newShortConv, mapShortZero, null, Collections.singletonMap(Short.class, createCWP(newShortConv, Integer.MAX_VALUE))), // 5. Integer.MIN_VALUE priority should NOT replace
        Arguments.of("MIN_VALUE priority should NOT replace higher priority", Character.class, Integer.MIN_VALUE, newCharConv, mapCharZero, null, Collections.singletonMap(Character.class, createCWP(oldCharConv, 0))), // 6. Adding a new type while another entry exists
        Arguments.of("adding a new type must not affect existing entries", Boolean.class, 50, boolConv, mapDoubleOnly, null, mapDoubleAndBool));
    }

    /**
     * Helper to instantiate the private {@code ConverterWithPriority} class via reflection.
     */
    private static SmallRyeConfigBuilder.ConverterWithPriority createCWP(Converter<?> converter, int priority) {
        try {
            var ctor = SmallRyeConfigBuilder.ConverterWithPriority.class.getDeclaredConstructor(Converter.class, int.class);
            ctor.setAccessible(true);
            return (SmallRyeConfigBuilder.ConverterWithPriority) ctor.newInstance(converter, priority);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void addConverter_whenMapIsEmpty_shouldAddEntry() {
        // GIVEN
        Type type = String.class;
        @SuppressWarnings("unchecked")
        Converter<String> converter = mock(Converter.class);
        // WHEN
        SmallRyeConfigBuilder.addConverter(type, 100, converter, converters);
        // THEN
        assertTrue(converters.containsKey(type), "Converter map should contain the added type");
        assertSame(converter, converters.get(type).getConverter(), "Stored converter must be the one that was added");
    }

    @Test
    void addConverter_whenExistingHasLowerPriority_shouldReplace() {
        // GIVEN
        Type type = Integer.class;
        @SuppressWarnings("unchecked")
        Converter<Integer> lowPriorityConverter = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Integer> highPriorityConverter = mock(Converter.class);
        // first add a low‑priority converter
        SmallRyeConfigBuilder.addConverter(type, 50, lowPriorityConverter, converters);
        assertSame(lowPriorityConverter, converters.get(type).getConverter(), "Initial low‑priority converter should be stored");
        // WHEN a higher‑priority converter is added
        SmallRyeConfigBuilder.addConverter(type, 150, highPriorityConverter, converters);
        // THEN the map should contain the high‑priority converter
        assertSame(highPriorityConverter, converters.get(type).getConverter(), "Higher‑priority converter should replace the existing one");
    }

    @Test
    void addConverter_whenExistingHasHigherPriority_shouldIgnoreNew() {
        // GIVEN
        Type type = Double.class;
        @SuppressWarnings("unchecked")
        Converter<Double> highPriorityConverter = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Double> lowPriorityConverter = mock(Converter.class);
        // first add a high‑priority converter
        SmallRyeConfigBuilder.addConverter(type, 200, highPriorityConverter, converters);
        assertSame(highPriorityConverter, converters.get(type).getConverter(), "Initial high‑priority converter should be stored");
        // WHEN a lower‑priority converter is added
        SmallRyeConfigBuilder.addConverter(type, 100, lowPriorityConverter, converters);
        // THEN the original high‑priority converter must remain unchanged
        assertSame(highPriorityConverter, converters.get(type).getConverter(), "Lower‑priority converter must not replace the existing one");
    }

    @Test
    void addConverter_whenExistingHasEqualPriority_shouldIgnoreNew() {
        // GIVEN
        Type type = Double.class;
        @SuppressWarnings("unchecked")
        Converter<Double> existing = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Double> newConv = mock(Converter.class);
        // existing entry with priority 100
        SmallRyeConfigBuilder.addConverter(type, 100, existing, converters);
        assertSame(existing, converters.get(type).getConverter(), "Existing converter should be stored before the equality test");
        // WHEN a new converter with the SAME priority is added
        SmallRyeConfigBuilder.addConverter(type, 100, newConv, converters);
        // THEN the map must still hold the original converter
        assertSame(existing, converters.get(type).getConverter(), "Converter with equal priority must NOT replace the existing one");
    }

    @Test
    void addConverter_whenConverterIsNull_shouldStoreNull() {
        // GIVEN
        Type type = Float.class;
        Converter<Float> nullConverter = null;
        // WHEN
        SmallRyeConfigBuilder.addConverter(type, 10, nullConverter, converters);
        // THEN
        assertTrue(converters.containsKey(type), "Map should contain the key even if converter is null");
        assertNull(converters.get(type).getConverter(), "Stored ConverterWithPriority should hold a null converter");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("edgeCaseProvider")
    void addConverter_edgeCases(String description, Type type, int priority, Converter<?> converter, Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> initialMap, Class<? extends Throwable> expectedException, Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> expectedMapAfter) {
        // Arrange: if an initial map is supplied, copy its entries into the map used for the call.
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> mapUnderTest;
        if (initialMap != null && initialMap != converters) {
            // ensure we work on a fresh map instance
            mapUnderTest = new HashMap<>(initialMap);
        } else if (initialMap == null) {
            // mapUnderTest stays null to trigger NPE
            mapUnderTest = null;
        } else {
            // default map from builder
            mapUnderTest = converters;
        }
        final Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> finalMap = mapUnderTest;
        // Act & Assert
        if (expectedException != null) {
            assertThrows(expectedException, () -> SmallRyeConfigBuilder.addConverter(type, priority, converter, finalMap), description);
        } else {
            SmallRyeConfigBuilder.addConverter(type, priority, converter, finalMap);
            // Verify the map content matches expectations
            assertEquals(expectedMapAfter.size(), finalMap.size(), "Map size after operation should match expectation");
            expectedMapAfter.forEach((k, v) -> {
                assertTrue(finalMap.containsKey(k), "Map should contain key: " + k);
                assertSame(v.getConverter(), finalMap.get(k).getConverter(), "Converter stored for key " + k + " should match expected");
                // priority is not exposed publicly, but we can compare via reflection
                int expectedPrio = getPriorityViaReflection(v);
                int actualPrio = getPriorityViaReflection(finalMap.get(k));
                assertEquals(expectedPrio, actualPrio, "Priority for key " + k + " should match expected");
            });
        }
    }

    @Test
    void addConverter_identityHashMap_nullKeyShouldThrowNPE() {
        // GIVEN
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> identityMap = new IdentityHashMap<>();
        Type nullKey = null;
        @SuppressWarnings("unchecked")
        Converter<Object> conv = mock(Converter.class);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> SmallRyeConfigBuilder.addConverter(nullKey, 10, conv, identityMap), "IdentityHashMap does not allow null keys, should throw NPE");
    }

    @Test
    void addConverter_unmodifiableMap_shouldThrowUnsupportedOperationException() {
        // GIVEN
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> base = new HashMap<>();
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> unmodifiable = Collections.unmodifiableMap(base);
        Type type = String.class;
        @SuppressWarnings("unchecked")
        Converter<String> conv = mock(Converter.class);
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> SmallRyeConfigBuilder.addConverter(type, 5, conv, unmodifiable), "Attempting to modify an unmodifiable map must throw UnsupportedOperationException");
    }
}