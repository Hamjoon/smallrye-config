package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.net.URI;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.time.Duration;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.UUID;

class SmallRyeConfig_getConverterOrNull_Test {

    private SmallRyeConfig config;

    /**
     * Reflection handle to the internal converters map.
     */
    private Map<Type, Converter<?>> convertersMap;

    /**
     * Dummy class used for “unknown type” scenarios.
     */
    private static final class UnknownType {
    }

    /* -------------------------------------------------------------
     *  Array conversion – component converter present
     * ------------------------------------------------------------- */
    @Nested
    @DisplayName("Array conversion – component converter present")
    class ArrayConversionPresent {

//         @Test
//         void intArray() {
//             @SuppressWarnings("unchecked")
//             Converter<int[]> conv = (Converter<int[]>) config.getConverterOrNull(int[].class);
//             assertNotNull(conv, "int[] converter should not be null");
//             int[] result = conv.convert("1,2,3");
//             assertArrayEquals(new int[] { 1, 2, 3 }, result);
//         }

//         @Test
//         void stringArray() {
//             @SuppressWarnings("unchecked")
//             Converter<String[]> conv = (Converter<String[]>) config.getConverterOrNull(String[].class);
//             assertNotNull(conv, "String[] converter should not be null");
//             String[] result = conv.convert("a,b,c");
//             assertArrayEquals(new String[] { "a", "b", "c" }, result);
//         }
    }

    /* -------------------------------------------------------------
     *  Implicit converter for array component type
     * ------------------------------------------------------------- */
    @Nested
    @DisplayName("Implicit converter for array component type")
    class ImplicitArrayComponent {

//         @Test
//         void durationArray() {
//             @SuppressWarnings("unchecked")
//             Converter<Duration[]> conv = (Converter<Duration[]>) config.getConverterOrNull(Duration[].class);
//             assertNotNull(conv, "Duration[] converter should be non‑null");
//             Duration[] result = conv.convert("PT1S,PT2S,PT3S");
//             assertArrayEquals(new Duration[] { Duration.ofSeconds(1), Duration.ofSeconds(2), Duration.ofSeconds(3) }, result);
//         }

//         @Test
//         void doubleArray() {
//             @SuppressWarnings("unchecked")
//             Converter<double[]> conv = (Converter<double[]>) config.getConverterOrNull(double[].class);
//             assertNotNull(conv, "double[] converter should be non‑null");
//             double[] result = conv.convert("1.5,2.5,3.0");
//             assertArrayEquals(new double[] { 1.5, 2.5, 3.0 }, result, 0.000001);
//         }
    }

    /* -------------------------------------------------------------
     *  Multi‑dimensional array conversion
     * ------------------------------------------------------------- */
    @Nested
    @DisplayName("Multi‑dimensional array conversion")
    class MultiDimensionalArray {

//         @Test
//         void int2DArray() {
//             @SuppressWarnings("unchecked")
//             Converter<int[][]> conv = (Converter<int[][]>) config.getConverterOrNull(int[][].class);
//             assertNotNull(conv, "int[][] converter should be non‑null");
//             // convention: ';' separates inner arrays
//             int[][] result = conv.convert("1,2;3,4;5,6");
//             assertEquals(3, result.length);
//             assertArrayEquals(new int[] { 1, 2 }, result[0]);
//             assertArrayEquals(new int[] { 3, 4 }, result[1]);
//             assertArrayEquals(new int[] { 5, 6 }, result[2]);
//         }

//         @Test
//         void string3DArray() {
//             @SuppressWarnings("unchecked")
//             Converter<String[][][]> conv = (Converter<String[][][]>) config.getConverterOrNull(String[][][].class);
//             assertNotNull(conv, "String[][][] converter should be non‑null");
//             // Example string: "a,b;c,d|e,f;g,h" where '|' separates top‑level arrays,
//             // ';' separates second level, ',' separates leaf strings.
//             String source = "a,b;c,d|e,f;g,h";
//             String[][][] result = conv.convert(source);
//             assertEquals(2, result.length);
//             assertArrayEquals(new String[][] { { "a", "b" }, { "c", "d" } }, result[0]);
//             assertArrayEquals(new String[][] { { "e", "f" }, { "g", "h" } }, result[1]);
//         }
    }

    @BeforeEach
    void setUp() throws Exception {
        // Build a fresh config for every test to avoid cross‑test contamination.
        config = new SmallRyeConfigBuilder().build();
        // Obtain the private 'converters' field via reflection.
        Field field = SmallRyeConfig.class.getDeclaredField("converters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Type, Converter<?>> map = (Map<Type, Converter<?>>) field.get(config);
        convertersMap = map;
    }

    /**
     * Helper to assert array equality without dealing with generic type erasure.
     */
    private static void assertArrayEquals(Integer[] expected, Integer[] actual) {
        assertEquals(expected.length, actual.length, "Array length differs");
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], actual[i], 0.000001, "Element at index " + i + " differs");
        }
    }

    /**
     * Simple assertion that a converter can convert the given string to the expected value.
     */
    private static <T> void assertConversion(Converter<T> converter, String source, T expected) {
        T actual = converter.convert(source);
        assertEquals(expected, actual, "Converter should produce the expected value");
    }

    /**
     * Inserts a bogus entry (non‑Converter) into the internal map for the given key.
     */
    private void injectInvalidMapEntry(Class<?> key, Object bogusValue) {
        convertersMap.put(key, (Converter<?>) bogusValue);
    }

    private static Stream<Arguments> primitiveProvider() {
        return Stream.of(Arguments.of(int.class, Integer.class), Arguments.of(boolean.class, Boolean.class), Arguments.of(double.class, Double.class));
    }

    private static Stream<Arguments> implicitProvider() {
        return Stream.of(Arguments.of(Duration.class), Arguments.of(UUID.class));
    }

    /**
     * Verify that a known exact converter (e.g. {@code Integer}) is returned.
     */
    @Test
    void getExactConverter() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        Converter<Integer> conv = cfg.getConverterOrNull(Integer.class);
        assertNotNull(conv, "Converter for Integer should not be null");
        assertEquals(42, conv.convert("42"));
    }

    /**
     * Verify that a primitive type (e.g. {@code int}) is resolved to the wrapper's converter.
     */
    @Test
    void getPrimitiveConverter() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        @SuppressWarnings("unchecked")
        Converter<Integer> conv = (Converter<Integer>) cfg.getConverterOrNull(int.class);
        assertNotNull(conv, "Converter for primitive int should not be null");
        assertEquals(7, conv.convert("7"));
    }

    /**
     * Verify that an array type (e.g. {@code Integer[]}) is resolved via the component converter.
     */
    @Test
    void getArrayConverter() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        @SuppressWarnings("unchecked")
        Converter<Integer[]> conv = (Converter<Integer[]>) cfg.getConverterOrNull(Integer[].class);
        assertNotNull(conv, "Converter for Integer[] should be not null");
        Integer[] result = conv.convert("1,2,3");
        assertArrayEquals(new Integer[] { 1, 2, 3 }, result);
    }

    /**
     * Verify that an implicit converter (e.g. {@code java.net.URI}) is created on demand.
     */
    @Test
    void getImplicitConverter() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        Converter<URI> conv = cfg.getConverterOrNull(URI.class);
        assertNotNull(conv, "Implicit converter for URI should not be null");
        URI uri = conv.convert("http://example.com/path");
        assertEquals("http", uri.getScheme());
        assertEquals("example.com", uri.getHost());
        assertEquals("/path", uri.getPath());
    }

    /* -------------------------------------------------------------
     *  Exact converter present
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Exact converter present – String")
    void exactConverterPresent_String() {
        // The SmallRyeConfig builder registers a String converter by default.
        Converter<String> conv = config.getConverterOrNull(String.class);
        assertNotNull(conv, "String converter should be present");
        assertConversion(conv, "hello", "hello");
    }

    /* -------------------------------------------------------------
     *  Primitive type handling
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: primitive {0}")
    @MethodSource("primitiveProvider")
    void primitiveTypeHandling(Class<?> primitive, Class<?> wrapper) {
        @SuppressWarnings("unchecked")
        Converter<Object> conv = (Converter<Object>) config.getConverterOrNull(primitive);
        assertNotNull(conv, "Converter for primitive " + primitive.getName() + " should not be null");
        Converter<?> wrapperConv = config.getConverterOrNull(wrapper);
        assertSame(wrapperConv, conv, "Primitive conversion should delegate to wrapper converter");
    }

    /* -------------------------------------------------------------
     *  Array conversion – component converter absent
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Array conversion – component converter absent (UnknownType[])")
    void arrayConversionComponentAbsent() {
        // No explicit nor implicit converter for UnknownType, so the call must return null.
        Converter<?> conv = config.getConverterOrNull(UnknownType[].class);
        assertNull(conv, "Converter for UnknownType[] should be null when component converter is missing");
    }

    /* -------------------------------------------------------------
     *  Implicit converter fallback (non‑primitive, non‑array)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: implicit {0}")
    @MethodSource("implicitProvider")
    void implicitConverterFallback(Class<?> type) {
        @SuppressWarnings("unchecked")
        Converter<Object> conv = (Converter<Object>) config.getConverterOrNull(type);
        assertNotNull(conv, "Implicit converter for " + type.getSimpleName() + " should not be null");
        if (type == Duration.class) {
            assertEquals(Duration.ofSeconds(42), conv.convert("PT42S"));
        } else if (type == UUID.class) {
            UUID expected = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
            assertEquals(expected, conv.convert(expected.toString()));
        }
    }

    /* -------------------------------------------------------------
     *  Null argument handling
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Null argument handling – should throw NPE")
    void nullArgument() {
        Executable call = () -> config.getConverterOrNull(null);
        assertThrows(NullPointerException.class, call, "Calling with null should throw NPE");
    }

    /* -------------------------------------------------------------
     *  Unknown non‑array type fallback
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Unknown non‑array type fallback – should return null")
    void unknownNonArrayFallback() {
        Converter<?> conv = config.getConverterOrNull(UnknownType.class);
        assertNull(conv, "Converter for unknown non‑array type should be null");
    }

    /* -------------------------------------------------------------
     *  Implicit converter caching side‑effect
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Implicit converter caching – UUID")
    void implicitConverterCaching() {
        assertFalse(convertersMap.containsKey(UUID.class), "Map should not contain UUID before first call");
        Converter<UUID> conv = config.getConverterOrNull(UUID.class);
        assertNotNull(conv, "UUID converter should be created on first call");
        assertTrue(convertersMap.containsKey(UUID.class), "Map should now contain UUID entry after computeIfAbsent");
        assertSame(conv, convertersMap.get(UUID.class), "Cached instance must be the same as returned instance");
    }

    /* -------------------------------------------------------------
     *  Incorrect map entry type – ClassCastException
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Incorrect map entry type – ClassCastException")
    void incorrectMapEntryType() {
        // Inject a non‑Converter value for String.class.
        injectInvalidMapEntry(String.class, "I am not a converter");
        Executable call = () -> config.getConverterOrNull(String.class);
        assertThrows(ClassCastException.class, call, "Retrieving a non‑Converter entry should throw ClassCastException");
    }
}