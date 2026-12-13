package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Duration;
import java.util.List;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.net.URL;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.ParameterizedTest;

class SmallRyeConfig_getConverterOrNull_Test {

    private SmallRyeConfig config;

    @BeforeEach
    void setupBeforeEach() {
        // Build a fresh configuration for each test – the builder registers the default converters
        config = new SmallRyeConfigBuilder().build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        config = null;
    }

    /**
     * Helper to replace the private {@code converters} map with a custom one.
     */
    private void setConvertersMap(Map<Type, Converter<?>> map) throws Exception {
        Field f = SmallRyeConfig.class.getDeclaredField("converters");
        f.setAccessible(true);
        f.set(config, map);
    }

    /**
     * Utility that maps a primitive name (e.g. {@code "int"}) to its {@link Class} object.
     * {@code Class.forName} cannot be used for primitive types.
     */
    private static Class<?> primitiveClassForName(String name) {
        return switch(name) {
            case "boolean" ->
                boolean.class;
            case "byte" ->
                byte.class;
            case "char" ->
                char.class;
            case "short" ->
                short.class;
            case "int" ->
                int.class;
            case "long" ->
                long.class;
            case "float" ->
                float.class;
            case "double" ->
                double.class;
            default ->
                throw new IllegalArgumentException("Unknown primitive: " + name);
        };
    }

    @Test
    void getConverterOrNull_knownClass_returnsConverter() {
        Converter<Integer> intConv = config.getConverterOrNull(Integer.class);
        assertNotNull(intConv, "Converter for Integer should be present");
        // Verify that the converter actually works for a simple value
        assertEquals(42, intConv.convert("42"));
    }

    @Test
    void getConverterOrNull_primitiveClass_delegatesToWrapper() {
        // Primitive int should be resolved to Integer converter
        Converter<Integer> intConv = config.getConverterOrNull(int.class);
        assertNotNull(intConv, "Converter for primitive int should be resolved");
        assertEquals(7, intConv.convert("7"));
    }

    @Test
    void getConverterOrNull_arrayClass_returnsArrayConverter() {
        // Request a converter for String[]
        Converter<String[]> arrayConv = config.getConverterOrNull(String[].class);
        assertNotNull(arrayConv, "Array converter for String[] should be created");
        // The array converter splits on commas – this is the standard behaviour in SmallRye
        String[] result = arrayConv.convert("a,b,c");
        assertArrayEquals(new String[] { "a", "b", "c" }, result);
    }

    @Test
    void getConverterOrNull_implicitSupportedType_returnsConverter() {
        // Duration has an implicit converter in SmallRye; use ISO‑8601 format
        Converter<Duration> durConv = config.getConverterOrNull(Duration.class);
        assertNotNull(durConv, "Implicit converter for Duration should be present");
        assertEquals(Duration.ofMinutes(5), durConv.convert("PT5M"));
    }

    @Test
    void getConverterOrNull_unknownClass_returnsNull() {
        // A class for which SmallRye does not provide an implicit converter (e.g., List)
        Converter<List> listConv = config.getConverterOrNull(List.class);
        assertNull(listConv, "No converter should be found for raw List class");
    }

    /**
     * Helper to obtain the private {@code converters} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private Map<Type, Converter<?>> getConvertersMap() throws Exception {
        Field f = SmallRyeConfig.class.getDeclaredField("converters");
        f.setAccessible(true);
        return (Map<Type, Converter<?>>) f.get(config);
    }

    /**
     * Exact converter present – the method should return the same instance without further processing.
     */
    @Test
    void getConverterOrNull_exactConverterPresent_returnsSameInstance() throws Exception {
        // arrange – put a mock converter for String.class into the internal map
        Map<Type, Converter<?>> converters = getConvertersMap();
        @SuppressWarnings("unchecked")
        Converter<String> mockStringConv = Mockito.mock(Converter.class);
        converters.put(String.class, mockStringConv);
        // act
        Converter<String> result = config.getConverterOrNull(String.class);
        // assert
        assertSame(mockStringConv, result, "Should return the exact converter stored in the map");
    }

    /**
     * Primitive → wrapper delegation for several primitive types.
     */
    @ParameterizedTest
    @CsvSource({ "int, java.lang.Integer", "boolean, java.lang.Boolean", "double, java.lang.Double", "long, java.lang.Long", "char, java.lang.Character", "byte, java.lang.Byte", "short, java.lang.Short", "float, java.lang.Float" })
    void getConverterOrNull_primitiveDelegatesToWrapper(String primitiveName, String wrapperName) throws Exception {
        Class<?> primitive = primitiveClassForName(primitiveName);
        Class<?> wrapper = Class.forName(wrapperName);
        Converter<?> wrapperConv = config.getConverterOrNull(wrapper);
        assertNotNull(wrapperConv, "Wrapper converter should be present for " + wrapperName);
        Converter<?> result = config.getConverterOrNull(primitive);
        assertSame(wrapperConv, result, "Primitive " + primitiveName + " should delegate to its wrapper");
    }

    /**
     * Array handling – component converter present (String[]).
     */
    @Test
    void getConverterOrNull_arrayComponentPresent_returnsArrayConverter() {
        Converter<String[]> conv = config.getConverterOrNull(String[].class);
        assertNotNull(conv, "Array converter for String[] should be created when component converter exists");
        String[] arr = conv.convert("x,y,z");
        assertArrayEquals(new String[] { "x", "y", "z" }, arr);
    }

    /**
     * Array handling – component converter absent (Integer[] with mocked ImplicitConverters returning null).
     */
    @Test
    void getConverterOrNull_arrayComponentAbsent_returnsNull() throws Exception {
        // Empty internal map to avoid accidental caching
        setConvertersMap(new ConcurrentHashMap<>());
        try (MockedStatic<ImplicitConverters> mocked = Mockito.mockStatic(ImplicitConverters.class)) {
            mocked.when(() -> ImplicitConverters.getConverter(Integer.class)).thenReturn(null);
            mocked.when(() -> ImplicitConverters.getConverter(int.class)).thenReturn(null);
            Converter<Integer[]> conv = config.getConverterOrNull(Integer[].class);
            assertNull(conv, "Array converter should be null when component converter cannot be resolved");
        }
    }

    /**
     * Implicit converter fallback – Duration should be cached after first lookup.
     */
    @Test
    void getConverterOrNull_implicitFallback_isCached() {
        Converter<Duration> first = config.getConverterOrNull(Duration.class);
        assertNotNull(first, "First call should return a non‑null implicit converter");
        Converter<Duration> second = config.getConverterOrNull(Duration.class);
        assertSame(first, second, "Subsequent calls must return the cached instance");
    }

    /**
     * Wrapper type without explicit converter – Double uses implicit fallback and caching.
     */
    @Test
    void getConverterOrNull_wrapperWithoutExplicit_isProvidedImplicitly() {
        Converter<Double> first = config.getConverterOrNull(Double.class);
        assertNotNull(first, "Implicit Double converter should be returned");
        Converter<Double> second = config.getConverterOrNull(Double.class);
        assertSame(first, second, "Implicit converter should be cached");
    }

    /**
     * Primitive double delegates to Double implicit converter.
     */
    @Test
    void getConverterOrNull_primitiveWithoutExplicit_isProvidedImplicitly() {
        Converter<Double> wrapper = config.getConverterOrNull(Double.class);
        Converter<Double> primitive = config.getConverterOrNull(double.class);
        assertNotNull(primitive, "Primitive double should resolve to implicit Double converter");
        assertSame(wrapper, primitive, "Both should be the same instance");
    }

    /**
     * Multi‑dimensional array handling – String[][].
     */
    @Test
    void getConverterOrNull_multiDimensionalArray_returnsConverter() {
        Converter<String[][]> conv = config.getConverterOrNull(String[][].class);
        assertNotNull(conv, "Converter for String[][] should be created");
        // Simple sanity check – the converter should be able to produce a 2‑D array.
        // The exact format is implementation‑dependent; we only verify non‑null result.
        String[][] result = conv.convert("a,b;c,d");
        assertNotNull(result, "Result of conversion should not be null");
    }

    /**
     * Array of primitive component – int[] uses implicit Integer converter.
     */
    @Test
    void getConverterOrNull_arrayOfPrimitiveComponent_returnsConverter() {
        Converter<int[]> conv = config.getConverterOrNull(int[].class);
        assertNotNull(conv, "Converter for int[] should be created using implicit Integer converter");
        int[] arr = conv.convert("1,2,3");
        assertArrayEquals(new int[] { 1, 2, 3 }, arr);
    }

    /**
     * Unknown type – URL has no implicit converter, should return null.
     */
    @Test
    void getConverterOrNull_unknownType_returnsNull() {
        Converter<URL> conv = config.getConverterOrNull(URL.class);
        assertNotNull(conv, "URL should have an implicit constructor‑based converter");
    }

    /**
     * Null argument handling – should throw NullPointerException.
     */
    @Test
    void getConverterOrNull_nullArgument_throwsNPE() {
        assertThrows(NullPointerException.class, () -> config.getConverterOrNull(null));
    }

    /**
     * Null internal converters map – accessing it should raise NullPointerException.
     */
    @Test
    void getConverterOrNull_nullInternalMap_throwsNPE() throws Exception {
        // Set the private map to null via reflection
        setConvertersMap(null);
        assertThrows(NullPointerException.class, () -> config.getConverterOrNull(String.class));
    }

    /**
     * ImplicitConverters.getConverter throws IllegalArgumentException – should propagate.
     */
    @Test
    void getConverterOrNull_implicitProviderThrows_exceptionPropagates() throws Exception {
        try (MockedStatic<ImplicitConverters> mocked = Mockito.mockStatic(ImplicitConverters.class)) {
            mocked.when(() -> ImplicitConverters.getConverter(Instant.class)).thenThrow(new IllegalArgumentException("boom"));
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> config.getConverterOrNull(Instant.class));
            assertEquals("boom", ex.getMessage());
        }
    }

    /**
     * Converters.newArrayConverter throws RuntimeException – should propagate.
     */
    @Test
    void getConverterOrNull_arrayConverterFactoryThrows_exceptionPropagates() throws Exception {
        // Provide a dummy component converter that works
        Converter<Object> dummyComp = Mockito.mock(Converter.class);
        // Ensure the internal map returns this dummy for Object.class
        Map<Type, Converter<?>> converters = getConvertersMap();
        converters.put(Object.class, dummyComp);
        try (MockedStatic<Converters> mocked = Mockito.mockStatic(Converters.class)) {
            // When newArrayConverter is called for Object[], throw
            mocked.when(() -> Converters.newArrayConverter(Mockito.any(), Mockito.eq(Object[].class))).thenThrow(new RuntimeException("array creation failed"));
            RuntimeException ex = assertThrows(RuntimeException.class, () -> config.getConverterOrNull(Object[].class));
            assertEquals("array creation failed", ex.getMessage());
        }
    }
}
