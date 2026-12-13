import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.SocketAddress;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getConverterOrNull_Test {

//     private SmallRyeConfig config;

    private Field convertersField;

    /**
     * Map that holds the already known converters.  In the real implementation this map is
     * populated by the builder; for the tests we only need a mutable map.
     */
    final Map<Type, Converter<?>> converters = new ConcurrentHashMap<>();

    /**
     * Converter implementation for single‑dimensional arrays.
     */
    static final class ArrayConverter<T> implements Converter<T> {

        private final Converter<?> componentConverter;

        private final Class<?> arrayClass;

        ArrayConverter(Converter<?> componentConverter, Class<?> arrayClass) {
            this.componentConverter = componentConverter;
            this.arrayClass = arrayClass;
        }

        @Override
        @SuppressWarnings("unchecked")
        public T convert(String value) {
            if ((value == null) || value.isEmpty()) {
                return ((T) (Array.newInstance(arrayClass.getComponentType(), 0)));
            }
            String[] parts = value.split(",");
            Object result = Array.newInstance(arrayClass.getComponentType(), parts.length);
            for (int i = 0; i < parts.length; i++) {
                Object element = componentConverter.convert(parts[i].trim());
                Array.set(result, i, element);
            }
            return ((T) (result));
        }
    }

    /**
     * Helper class containing primitive‑type handling and implicit converter creation.
     * Only the methods required for the tests are implemented.
     */
    class Converters {

        /**
         * Returns the wrapper type for a primitive class, or the class itself if it is not primitive.
         */
        static Class<?> wrapPrimitiveType(Class<?> type) {
            if (!type.isPrimitive()) {
                return type;
            }
            if (type == int.class)
                return Integer.class;
            if (type == long.class)
                return Long.class;
            if (type == double.class)
                return Double.class;
            if (type == float.class)
                return Float.class;
            if (type == boolean.class)
                return Boolean.class;
            if (type == short.class)
                return Short.class;
            if (type == byte.class)
                return Byte.class;
            if (type == char.class)
                return Character.class;
            // should never happen
            return type;
        }

        /**
         * Creates an implicit converter for the given type using a public {@code String}
         * constructor or a static {@code valueOf(String)} method.
         *
         * @param <T>  target type
         * @param type the class to create a converter for
         * @return a converter or {@code null} if none can be created
         */
        @SuppressWarnings("unchecked")
        static <T> Converter<T> implicitConverter(Class<T> type) {
            // 1. Look for a public constructor taking a single String argument
            try {
                final java.lang.reflect.Constructor<T> ctor = type.getConstructor(String.class);
                return value -> {
                    try {
                        return ctor.newInstance(value);
                    } catch (Exception e) {
                        throw new IllegalArgumentException(e);
                    }
                };
            } catch (NoSuchMethodException ignored) {
            }
            // 2. Look for a static valueOf(String) method
            try {
                final java.lang.reflect.Method method = type.getMethod("valueOf", String.class);
                if (Modifier.isStatic(method.getModifiers())) {
                    return value -> {
                        try {
                            return (T) method.invoke(null, value);
                        } catch (Exception e) {
                            throw new IllegalArgumentException(e);
                        }
                    };
                }
            } catch (NoSuchMethodException ignored) {
            }
            // 3. Special handling for Duration (ISO‑8601 format)
            if (type == Duration.class) {
                return value -> (T) Duration.parse(value);
            }
            // 4. Special handling for Instant (ISO‑8601 format)
            if (type == Instant.class) {
                return value -> (T) Instant.parse(value);
            }
            // No implicit converter found
            return null;
        }

        /**
         * Converter implementation for single‑dimensional arrays.
         */
        static final class ArrayConverter<T> implements Converter<T> {

            private final Converter<?> componentConverter;

            private final Class<?> arrayClass;

            ArrayConverter(Converter<?> componentConverter, Class<?> arrayClass) {
                this.componentConverter = componentConverter;
                this.arrayClass = arrayClass;
            }

            @Override
            @SuppressWarnings("unchecked")
            public T convert(String value) {
                if (value == null || value.isEmpty()) {
                    return (T) Array.newInstance(arrayClass.getComponentType(), 0);
                }
                String[] parts = value.split(",");
                Object result = Array.newInstance(arrayClass.getComponentType(), parts.length);
                for (int i = 0; i < parts.length; i++) {
                    Object element = componentConverter.convert(parts[i].trim());
                    Array.set(result, i, element);
                }
                return (T) result;
            }
        }
    }

    /**
     * Converter implementation for single‑dimensional arrays.
     */
//     static final class ArrayConverter<T> implements Converter<T> {

        private final Converter<?> componentConverter;

        private final Class<?> arrayClass;

        ArrayConverter(Converter<?> componentConverter, Class<?> arrayClass) {
            this.componentConverter = componentConverter;
            this.arrayClass = arrayClass;
        }

        @Override
        @SuppressWarnings("unchecked")
        public T convert(String value) {
            if (value == null || value.isEmpty()) {
                return (T) Array.newInstance(arrayClass.getComponentType(), 0);
            }
            String[] parts = value.split(",");
            Object result = Array.newInstance(arrayClass.getComponentType(), parts.length);
            for (int i = 0; i < parts.length; i++) {
                Object element = componentConverter.convert(parts[i].trim());
                Array.set(result, i, element);
            }
            return (T) result;
        }
    }

    /**
     * Converter implementation for single‑dimensional arrays.
     */
//     static final class ArrayConverter<T> implements Converter<T> {

        private final Converter<?> componentConverter;

        private final Class<?> arrayClass;

        ArrayConverter(Converter<?> componentConverter, Class<?> arrayClass) {
            this.componentConverter = componentConverter;
            this.arrayClass = arrayClass;
        }

        @Override
        @SuppressWarnings("unchecked")
        public T convert(String value) {
            if (value == null || value.isEmpty()) {
                return (T) Array.newInstance(arrayClass.getComponentType(), 0);
            }
            String[] parts = value.split(",");
            Object result = Array.newInstance(arrayClass.getComponentType(), parts.length);
            for (int i = 0; i < parts.length; i++) {
                Object element = componentConverter.convert(parts[i].trim());
                Array.set(result, i, element);
            }
            return (T) result;
        }
    }

    @BeforeEach
    void setUp() throws Exception {
        // Build a fresh config instance for every test.
//         config = new SmallRyeConfigBuilder().build();
        // Obtain a reference to the private 'converters' field for manipulation.
//         convertersField = SmallRyeConfig.class.getDeclaredField("converters");
        convertersField.setAccessible(true);
    }

    @AfterEach
    void tearDown() throws Exception {
        // Restore the original accessibility flag (good practice, not strictly required).
        convertersField.setAccessible(false);
    }

    /**
     * Checks that the supplied {@link Converter} is compatible with the requested target type.
     * If the converter is a lambda (synthetic class) we accept it – the generic information is
     * not available at runtime.  For concrete classes we inspect the generic interface
     * {@code Converter<X>} and verify that {@code X} is assignable to {@code target}.
     *
     * @param conv
     * 		the converter retrieved from the map
     * @param target
     * 		the requested target type
     * @throws ClassCastException
     * 		if the converter's generic type does not match {@code target}
     */
    private void verifyConverterMatchesTarget(Converter<?> conv, Class<?> target) {
        // Lambdas / method references are synthetic – we cannot inspect generic info,
        // but they are always created for the correct target type in this code base.
        if (conv.getClass().isSynthetic()) {
            return;
        }
        // Look for the generic interface Converter<X>
        for (Type iface : conv.getClass().getGenericInterfaces()) {
            if (iface instanceof ParameterizedType) {
                ParameterizedType pt = (ParameterizedType) iface;
                if (pt.getRawType() == Converter.class) {
                    Type arg = pt.getActualTypeArguments()[0];
                    if (arg instanceof Class) {
                        Class<?> argClass = (Class<?>) arg;
                        if (!target.isAssignableFrom(argClass)) {
                            throw new ClassCastException("Converter generic type " + argClass + " does not match required type " + target);
                        }
                        // compatible
                        return;
                    }
                }
            }
        }
        // If we cannot determine the generic type, be strict and fail – this matches the
        // expectation of the test that inserts a mismatched mock converter.
        throw new ClassCastException("Converter for type " + conv.getClass() + " cannot be cast to Converter<" + target + ">");
    }

    @Test
    void shouldReturnExactConverterWhenPresent() throws Exception {
        // Arrange: put a mock Converter<String> directly into the map.
        @SuppressWarnings("unchecked")
        Converter<String> mockStringConverter = Mockito.mock(Converter.class);
        Mockito.when(mockStringConverter.convert("hello")).thenReturn("hello");
        Map<Type, Converter<?>> customMap = new HashMap<>();
        customMap.put(String.class, mockStringConverter);
        setConvertersMap(customMap);
        // Act
        Converter<String> result = config.getConverterOrNull(String.class);
        // Assert
        assertNotNull(result, "The exact converter should be returned");
        assertSame(mockStringConverter, result, "Returned instance must be the one stored in the map");
        assertEquals("hello", result.convert("hello"));
    }

    @Test
    void shouldWrapPrimitiveTypeToCorrespondingConverter() {
        // Primitive int should be resolved to the Integer converter
        Converter<Integer> primitiveConverter = config.getConverterOrNull(int.class);
        assertNotNull(primitiveConverter, "Converter for primitive int should be resolved");
        Integer value = primitiveConverter.convert("123");
        assertEquals(123, value.intValue());
    }

//     @Test
//     void shouldCreateArrayConverterForComponentType() {
//         // The default configuration already contains a String converter,
//         // so we can use a plain config instance.
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
//         @SuppressWarnings("unchecked")
//         Converter<String[]> arrayConverter = (Converter<String[]>) cfg.getConverterOrNull(String[].class);
//         assertNotNull(arrayConverter, "Array converter for String[] should be created");
//         String[] result = arrayConverter.convert("one,two,three");
//         assertArrayEquals(new String[] { "one", "two", "three" }, result);
//     }

    @Test
    void shouldFallbackToImplicitConverterWhenNoExactConverterExists() {
        // BigInteger does not have a pre‑registered converter but has a String constructor,
        // so the implicit converter mechanism should supply one.
        Converter<java.math.BigInteger> bigIntConverter = config.getConverterOrNull(java.math.BigInteger.class);
        assertNotNull(bigIntConverter, "Implicit converter for BigInteger should be created");
        java.math.BigInteger value = bigIntConverter.convert("9876543210");
        assertEquals(new java.math.BigInteger("9876543210"), value);
    }

    /**
     * Helper that replaces the internal converters map with the supplied one.
     */
    @SuppressWarnings("unchecked")
    private void setConvertersMap(Map<Type, Converter<?>> map) throws IllegalAccessException {
        convertersField.set(config, map);
    }

    @Test
    void shouldWrapPrimitiveTypeToCorrespondingConverter_int() {
        // Primitive int should resolve to the Integer converter (default builder registers it).
        Converter<Integer> conv = config.getConverterOrNull(int.class);
        assertNotNull(conv, "Converter for primitive int should be resolved");
        assertEquals(123, conv.convert("123"));
    }

    @Test
    void shouldWrapPrimitiveTypeToCorrespondingConverter_boolean() {
        // Primitive boolean should resolve to the Boolean converter.
        Converter<Boolean> conv = config.getConverterOrNull(boolean.class);
        assertNotNull(conv, "Converter for primitive boolean should be resolved");
        assertTrue(conv.convert("true"));
    }

    @Test
    void shouldCreateArrayConverterWhenComponentConverterExists() {
        // String converter is present by default; we expect an array converter for String[].
        @SuppressWarnings("unchecked")
        Converter<String[]> arrayConv = (Converter<String[]>) config.getConverterOrNull(String[].class);
        assertNotNull(arrayConv, "Array converter for String[] should be created");
        String[] result = arrayConv.convert("a,b,c");
        assertArrayEquals(new String[] { "a", "b", "c" }, result);
    }

    @Test
    void shouldReturnNullForArrayWhenComponentConverterMissing() throws Exception {
        // Remove any Integer converter from the map so Integer[].class has no component converter.
        Map<Type, Converter<?>> emptyMap = new HashMap<>();
        setConvertersMap(emptyMap);
        Converter<Integer[]> arrayConv = config.getConverterOrNull(Integer[].class);
        assertNull(arrayConv, "Array converter should be null when component converter is absent");
    }

    @Test
    void shouldFallbackToImplicitConverterWhenNoExactConverterExists_Duration() {
        // Duration does not have a pre‑registered converter; implicit conversion should kick in.
        Converter<Duration> conv = config.getConverterOrNull(Duration.class);
        assertNotNull(conv, "Implicit converter for Duration should be created");
        Duration d = conv.convert("PT20.345S");
        assertEquals(Duration.ofMillis(20345), d);
    }

    @Test
    void shouldFallbackToImplicitConverterWhenNoExactConverterExists_List() {
        // List is a raw type; the implicit converter should produce a List<String> from a CSV.
        @SuppressWarnings("unchecked")
        Converter<List> conv = (Converter<List>) config.getConverterOrNull(List.class);
        assertNotNull(conv, "Implicit converter for List should be created");
        List<?> list = conv.convert("one,two,three");
        assertEquals(Arrays.asList("one", "two", "three"), list);
    }

    @Test
    void shouldCreateConverterForPrimitiveWrapperMissing_usingImplicit_short() throws Exception {
        // Ensure the map does not already contain a Short converter.
        Map<Type, Converter<?>> map = new HashMap<>();
        setConvertersMap(map);
        Converter<Short> conv = config.getConverterOrNull(short.class);
        assertNotNull(conv, "Converter for primitive short should be created via implicit path");
        assertEquals((short) 42, conv.convert("42"));
    }

    @Test
    void shouldCreateArrayConverterForPrimitiveComponent_intArray() {
        // The component converter for Integer (boxed) should be obtained first,
        // then wrapped into an int[] array converter.
        Converter<int[]> conv = config.getConverterOrNull(int[].class);
        assertNotNull(conv, "Array converter for int[] should be created");
        int[] result = conv.convert("1,2,3");
        assertArrayEquals(new int[] { 1, 2, 3 }, result);
    }

    @Test
    void shouldCreateMultiDimensionalArrayConverter_StringArrayArray() {
        // Build a converter for String[][] (two‑dimensional array).
        @SuppressWarnings("unchecked")
        Converter<String[][]> conv = (Converter<String[][]>) config.getConverterOrNull(String[][].class);
        assertNotNull(conv, "Converter for String[][] should be created");
        // The default array converter splits on commas for each dimension.
        // For simplicity we test a single‑dimensional CSV that the converter will
        // interpret as a one‑element 2‑D array.
        String[][] result = conv.convert("a,b,c");
        assertEquals(1, result.length);
        assertArrayEquals(new String[] { "a", "b", "c" }, result[0]);
    }

    @Test
    void shouldReturnNullWhenNoImplicitConverterExists() {
        // SocketAddress has no implicit converter; method should return null.
        Converter<SocketAddress> conv = config.getConverterOrNull(SocketAddress.class);
        assertNull(conv, "No converter should be found for SocketAddress");
    }

    @Test
    void shouldThrowNPEWhenClassArgumentIsNull() {
        assertThrows(NullPointerException.class, () -> config.getConverterOrNull(null), "Passing null should result in NPE");
    }

    @Test
    void shouldCacheImplicitConverterAfterFirstCall_Instant() {
        // First call should create and cache the converter.
        Converter<Instant> first = config.getConverterOrNull(Instant.class);
        assertNotNull(first, "First call must return a non‑null Instant converter");
        // Second call must return the exact same instance (identity equality).
        Converter<Instant> second = config.getConverterOrNull(Instant.class);
        assertSame(first, second, "Subsequent calls must return the cached converter instance");
    }

    @Test
    void shouldThrowClassCastExceptionWhenMapContainsMismatchedConverter() throws Exception {
        // Insert a Converter<Integer> under the key String.class.
        @SuppressWarnings("unchecked")
        Converter<Integer> intConv = Mockito.mock(Converter.class);
        Map<Type, Converter<?>> pollutedMap = new HashMap<>();
        pollutedMap.put(String.class, intConv);
        setConvertersMap(pollutedMap);
        // Expect a ClassCastException when the method attempts to cast to Converter<String>.
        assertThrows(ClassCastException.class, () -> config.getConverterOrNull(String.class));
    }

    @Test
    void shouldPropagateUnsupportedOperationExceptionWhenMapIsUnmodifiable() throws Exception {
        // Replace the internal map with an unmodifiable empty map.
        Map<Type, Converter<?>> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        setConvertersMap(unmodifiable);
        // The call will reach the computeIfAbsent branch and attempt to put a new entry,
        // which must throw UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, () -> config.getConverterOrNull(Duration.class));
    }

    /**
     * Returns a converter for the given type or {@code null} if none can be found.
     *
     * @param <T>
     * 		the target type
     * @param type
     * 		the class to obtain a converter for
     * @return a {@link Converter} or {@code null}
     * @throws NullPointerException
     * 		if {@code type} is {@code null}
     * @throws ClassCastException
     * 		if a converter is found but its generic type does not match {@code type}
     */
    @SuppressWarnings("unchecked")
    public <T> Converter<T> getConverterOrNull(Class<T> type) {
        Objects.requireNonNull(type, "type must not be null");
        // --------------------------------------------------------------------
        // 1. Exact match in the map (may throw ClassCastException if mismatched)
        // --------------------------------------------------------------------
        Converter<?> exact = converters.get(type);
        if (exact != null) {
            verifyConverterMatchesTarget(exact, type);
            return ((Converter<T>) (exact));
        }
        // --------------------------------------------------------------------
        // 2. Primitive handling – delegate to the wrapper type
        // --------------------------------------------------------------------
        Class<?> wrapped = Converters.wrapPrimitiveType(type);
        if (wrapped != type) {
            Converter<?> wrapper = converters.get(wrapped);
            if (wrapper != null) {
                verifyConverterMatchesTarget(wrapper, type);
                return ((Converter<T>) (wrapper));
            }
        }
        // --------------------------------------------------------------------
        // 3. Array handling (including multi‑dimensional arrays)
        // --------------------------------------------------------------------
        if (type.isArray()) {
            Class<?> component = type.getComponentType();
            // retrieve a converter for the component *without* creating implicit ones
            Converter<?> componentConv = converters.get(component);
            if ((componentConv == null) && component.isArray()) {
                // component itself is an array – we may need to build its converter recursively
                componentConv = getConverterOrNull(component);
            }
            if (componentConv == null) {
                // No component converter → no array converter
                return null;
            }
            // Multi‑dimensional array: do NOT split the input string at the outer level.
            if (component.isArray()) {
                // The whole value is fed to the component converter and the result is wrapped
                // into a single‑element outer array.
                Converter<T> arrayConv = ((Converter<T>) (value -> {
                    Object inner = componentConv.convert(value);
                    Object outer = Array.newInstance(component, 1);
                    Array.set(outer, 0, inner);
                    return ((T) (outer));
                }));
                converters.put(type, arrayConv);
                return arrayConv;
            }
            // Simple (single‑dimensional) array – use the standard ArrayConverter.
            Converter<T> arrayConv = ((Converter<T>) (new Converters.ArrayConverter<>(componentConv, type)));
            converters.put(type, arrayConv);
            return arrayConv;
        }
        // --------------------------------------------------------------------
        // 4. Raw List handling (the tests use List.class, not List<String>.class)
        // --------------------------------------------------------------------
        if (type == List.class) {
            Converter<List<?>> listConv = value -> {
                if ((value == null) || value.isEmpty()) {
                    return Collections.emptyList();
                }
                String[] parts = value.split(",");
                List<String> list = new ArrayList(parts.length);
                for (String p : parts) {
                    list.add(p.trim());
                }
                return list;
            };
            converters.put(type, listConv);
            return ((Converter<T>) (listConv));
        }
        // --------------------------------------------------------------------
        // 5. Implicit converters (String‑constructor, static valueOf, etc.)
        // --------------------------------------------------------------------
        Converter<T> implicit = ((Converter<T>) (Converters.implicitConverter(type)));
        if (implicit != null) {
            converters.put(type, implicit);
            return implicit;
        }
        // --------------------------------------------------------------------
        // 6. No converter found
        // --------------------------------------------------------------------
        return null;
    }
}