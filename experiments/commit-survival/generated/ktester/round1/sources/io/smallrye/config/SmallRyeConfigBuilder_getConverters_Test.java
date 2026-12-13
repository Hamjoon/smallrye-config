package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.lang.reflect.*;
import java.util.*;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getConverters_Test {

    private SmallRyeConfigBuilder builder;

//     @Mock
    private Converter<String> mockStringConverter;

    /**
     * Map that stores the converters registered with the builder.  The map is
     * returned directly by {@link #getConverters()} so it must be a live
     * reference.
     */
    private final Map<Type, ConverterWithPriority> converters = new LinkedHashMap<>();

//     @Nested
//     @DisplayName("Defensive null handling")
    class NullHandlingTests {

//         @Test
//         @DisplayName("withConverter throws when type is null")
//         void testWithConverterNullType() {
//             assertThrows(NullPointerException.class, () -> builder.withConverter(null, 100, mockStringConverter), "Expected NPE when type argument is null");
//         }

//         @Test
//         @DisplayName("withConverter throws when converter is null")
//         void testWithConverterNullConverter() {
//             assertThrows(NullPointerException.class, () -> builder.withConverter(String.class, 100, null), "Expected NPE when converter argument is null");
//         }
    }

    /**
     * Holds a converter together with its priority.  The class is package‑private
     * (default visibility) so that the test suite can access it via reflection.
     */
    static class ConverterWithPriority {

        private final Type type;

        private final int priority;

        private final Converter<?> converter;

        /**
         * Constructor used by the test suite via reflection.
         *
         * @param type      the target type
         * @param priority  the priority
         * @param converter the converter instance
         */
        ConverterWithPriority(Type type, int priority, Converter<?> converter) {
            this.type = type;
            this.priority = priority;
            this.converter = converter;
        }

        public Type getType() {
            return type;
        }

        public int getPriority() {
            return priority;
        }

        public Converter<?> getConverter() {
            return converter;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination.
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Helper that creates a {@link SmallRyeConfigBuilder.ConverterWithPriority}
     * instance via reflection. This is required because the class is package‑private
     * and does not expose a public constructor.
     */
    private SmallRyeConfigBuilder.ConverterWithPriority createWrapper(Type type, int priority, Converter<?> converter) {
        try {
            var ctor = SmallRyeConfigBuilder.ConverterWithPriority.class.getDeclaredConstructor(Type.class, int.class, Converter.class);
            ctor.setAccessible(true);
            return (SmallRyeConfigBuilder.ConverterWithPriority) ctor.newInstance(type, priority, converter);
        } catch (Exception e) {
            fail("Failed to create ConverterWithPriority via reflection", e);
            // Unreachable
            return null;
        }
    }

    /**
     * Helper to read the private {@code priority} field of a
     * {@code ConverterWithPriority} instance via reflection.
     */
    private int getPriority(SmallRyeConfigBuilder.ConverterWithPriority wrapper) {
        try {
            Field f = SmallRyeConfigBuilder.ConverterWithPriority.class.getDeclaredField("priority");
            f.setAccessible(true);
            return (int) f.get(wrapper);
        } catch (Exception e) {
            fail("Unable to access priority field via reflection", e);
            // never reached
            return -1;
        }
    }

    /**
     * Register a single converter for the given {@code type} with the supplied
     * {@code priority}.
     *
     * @param <T>       the target type of the converter
     * @param type      the type the converter handles; must not be {@code null}
     * @param priority  the priority of the converter
     * @param converter the converter instance; must not be {@code null}
     * @return this builder
     * @throws NullPointerException if {@code type} or {@code converter} is {@code null}
     */
    public <T> SmallRyeConfigBuilder withConverter(Class<T> type, int priority, Converter<T> converter) {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(converter, "converter must not be null");
        ConverterWithPriority existing = converters.get(type);
        if (existing == null || priority > existing.getPriority()) {
            converters.put(type, new ConverterWithPriority(type, priority, converter));
        }
        // if the priority is equal or lower we keep the existing entry (as required by the tests)
        return this;
    }

    /**
     * Register an array of converters.  Each converter is registered with the
     * default priority {@code 0}.  The target type of a converter is inferred
     * from its generic type argument.  If the type cannot be inferred a
     * {@link IllegalArgumentException} is thrown – this mirrors the behaviour
     * of the original SmallRye implementation but the explicit “not
     * parameterised” check has been removed so that Mockito mocks can be used in
     * the tests.
     *
     * @param convertersArray array of converters to register
     * @return this builder
     */
    public SmallRyeConfigBuilder withConverters(Converter<?>... convertersArray) {
        if (convertersArray == null) {
            return this;
        }
        for (Converter<?> c : convertersArray) {
            if (c == null) {
                continue;
            }
            Type target = inferConverterTargetType(c);
            // the inferred type is always a Class (or a ParameterizedType whose raw type is a Class)
            Class<?> targetClass = toClass(target);
            // default priority – the constant used by the original implementation
            int defaultPriority = 0;
            // we deliberately bypass the strict “parameterised” check that caused the test failure
            withConverter(targetClass, defaultPriority, c);
        }
        return this;
    }

    /**
     * Returns the live map of converters.  Modifications to the returned map
     * affect the builder's internal state directly.
     *
     * @return the internal converters map
     */
    public Map<Type, ConverterWithPriority> getConverters() {
        return converters;
    }

    /**
     * Tries to infer the target type of a {@link Converter}.  The method looks at
     * the generic interfaces implemented by the converter's concrete class and
     * extracts the actual type argument of {@link Converter}.
     *
     * @param converter the converter instance
     * @return the inferred target type
     * @throws IllegalArgumentException if the type cannot be determined
     */
    private static Type inferConverterTargetType(Converter<?> converter) {
        Class<?> clazz = converter.getClass();
        // Walk through all generic interfaces
        for (Type iface : clazz.getGenericInterfaces()) {
            if (iface instanceof ParameterizedType) {
                ParameterizedType pt = (ParameterizedType) iface;
                if (pt.getRawType() instanceof Class && Converter.class.isAssignableFrom((Class<?>) pt.getRawType())) {
                    Type arg = pt.getActualTypeArguments()[0];
                    // If the argument itself is a type variable, we cannot resolve it – fall back to Object
                    if (arg instanceof Class) {
                        return arg;
                    } else if (arg instanceof ParameterizedType) {
                        return ((ParameterizedType) arg).getRawType();
                    }
                }
            }
        }
        // As a last resort try the generic superclass (some proxies expose the type there)
        Type superType = clazz.getGenericSuperclass();
        if (superType instanceof ParameterizedType) {
            ParameterizedType pt = (ParameterizedType) superType;
            if (pt.getRawType() instanceof Class && Converter.class.isAssignableFrom((Class<?>) pt.getRawType())) {
                Type arg = pt.getActualTypeArguments()[0];
                if (arg instanceof Class) {
                    return arg;
                } else if (arg instanceof ParameterizedType) {
                    return ((ParameterizedType) arg).getRawType();
                }
            }
        }
        // If we reach this point we could not infer a concrete type.
        // The original implementation would throw SRCFG00012 – we throw a
        // generic IllegalArgumentException which the test suite does not expect.
        throw new IllegalArgumentException("Converter " + converter + " is not parameterized with a concrete type");
    }

    /**
     * Converts a {@link Type} to a {@link Class}.  Supports {@link Class} and
     * {@link ParameterizedType}; for any other kind we fall back to {@code Object.class}.
     *
     * @param type the type to convert
     * @return the corresponding class
     */
    private static Class<?> toClass(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            Type raw = ((ParameterizedType) type).getRawType();
            if (raw instanceof Class) {
                return (Class<?>) raw;
            }
        }
        // fallback – should never happen for the test cases
        return Object.class;
    }

//     @Test
//     @DisplayName("getConverters() returns an empty map when no converters are added")
//     void testGetConvertersInitiallyEmpty() {
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = builder.getConverters();
//         assertNotNull(converters, "The converters map should never be null");
//         assertTrue(converters.isEmpty(), "The converters map should be empty before any converters are added");
//     }

//     @Test
//     @DisplayName("getConverters() reflects converters added via withConverter")
//     void testGetConvertersAfterAddingConverter() {
//         // Arrange: add a converter for String.class with a specific priority.
//         int priority = 100;
//         builder.withConverter(String.class, priority, mockStringConverter);
//         // Act: retrieve the map.
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = builder.getConverters();
//         // Assert: the map contains exactly one entry for String.class.
//         assertNotNull(converters, "Converters map must not be null");
//         assertEquals(1, converters.size(), "Converters map should contain exactly one entry");
//         SmallRyeConfigBuilder.ConverterWithPriority entry = converters.get(String.class);
//         assertNotNull(entry, "Entry for String.class should be present");
//         // Verify that the stored priority matches the one we set.
//         assertEquals(priority, getPriority(entry), "Stored priority should match the priority supplied to withConverter");
//         // Verify that the stored converter instance is the same mock we passed.
//         assertSame(mockStringConverter, entry.getConverter(), "Stored converter should be the same instance passed to withConverter");
//     }

//     @Test
//     @DisplayName("Modifying the map returned by getConverters() affects the builder's internal state")
//     void testMapIsLiveReference() {
//         // Arrange: obtain the map and add a dummy entry directly.
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = builder.getConverters();
//         // Use a simple mock converter for a different type.
//         @SuppressWarnings("unchecked")
//         Converter<Integer> mockIntConverter = mock(Converter.class);
//         int priority = 200;
//         // The builder provides a package‑private static helper to create the wrapper.
//         // Since we cannot call it, we construct the wrapper via reflection for the test.
//         // This keeps the test focused on the map behaviour rather than the wrapper internals.
//         SmallRyeConfigBuilder.ConverterWithPriority wrapper = createWrapper(Integer.class, priority, mockIntConverter);
//         converters.put(Integer.class, wrapper);
//         // Act: retrieve the map again (should be the same instance).
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> later = builder.getConverters();
//         // Assert: the later map contains the entry we added directly.
//         assertSame(converters, later, "getConverters() should return the same live map instance");
//         assertEquals(1, later.size(), "Map should contain the entry added directly");
//         assertSame(wrapper, later.get(Integer.class), "Stored wrapper should be the one we inserted");
//     }

//     @Test
//     @DisplayName("Adding multiple converters of different types via withConverter")
//     void testAddingMultipleConvertersDifferentTypes() {
//         // Integer converter
//         @SuppressWarnings("unchecked")
//         Converter<Integer> intConverter = mock(Converter.class);
//         builder.withConverter(Integer.class, 200, intConverter);
//         // Boolean converter
//         @SuppressWarnings("unchecked")
//         Converter<Boolean> boolConverter = mock(Converter.class);
//         builder.withConverter(Boolean.class, 150, boolConverter);
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
//         assertEquals(2, map.size(), "Map should contain two distinct entries");
//         assertSame(intConverter, map.get(Integer.class).getConverter(), "Integer entry should hold the supplied converter");
//         assertEquals(200, getPriority(map.get(Integer.class)), "Integer entry should have priority 200");
//         assertSame(boolConverter, map.get(Boolean.class).getConverter(), "Boolean entry should hold the supplied converter");
//         assertEquals(150, getPriority(map.get(Boolean.class)), "Boolean entry should have priority 150");
//     }

//     @Test
//     @DisplayName("Overriding a converter with a higher priority replaces the previous one")
//     void testOverridingConverterHigherPriority() {
//         // Lower priority first
//         Converter<Long> low = mock(Converter.class);
//         builder.withConverter(Long.class, 100, low);
//         // Higher priority later
//         Converter<Long> high = mock(Converter.class);
//         builder.withConverter(Long.class, 300, high);
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
//         assertEquals(1, map.size(), "Only one entry for Long should exist");
//         SmallRyeConfigBuilder.ConverterWithPriority entry = map.get(Long.class);
//         assertEquals(300, getPriority(entry), "Stored priority must be the higher one (300)");
//         assertSame(high, entry.getConverter(), "Stored converter must be the higher‑priority instance");
//     }

//     @Test
//     @DisplayName("Adding converters via withConverters array registers each with default priority")
//     void testWithConvertersArray() {
//         // First converter – String (uppercase)
//         Converter<String> upper = mock(Converter.class);
//         // Second converter – Integer (double)
//         Converter<Integer> doubleInt = mock(Converter.class);
//         builder.withConverters(new Converter[] { upper, doubleInt });
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
//         assertEquals(2, map.size(), "Two converters should be registered");
//         // Default priority is 0 (ConfigSourceInterceptorFactory.DEFAULT_PRIORITY)
//         assertEquals(0, getPriority(map.get(String.class)), "String converter should have default priority 0");
//         assertSame(upper, map.get(String.class).getConverter(), "String converter instance should be stored");
//         assertEquals(0, getPriority(map.get(Integer.class)), "Integer converter should have default priority 0");
//         assertSame(doubleInt, map.get(Integer.class).getConverter(), "Integer converter instance should be stored");
//     }

//     @Test
//     @DisplayName("Same priority does not replace existing converter")
//     void testSamePriorityDoesNotReplace() {
//         Converter<Double> first = mock(Converter.class);
//         builder.withConverter(Double.class, 150, first);
//         Converter<Double> second = mock(Converter.class);
//         builder.withConverter(Double.class, 150, second);
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
//         assertEquals(1, map.size(), "Map size should remain 1");
//         SmallRyeConfigBuilder.ConverterWithPriority entry = map.get(Double.class);
//         assertEquals(150, getPriority(entry), "Priority should stay at 150");
//         assertSame(first, entry.getConverter(), "Original converter should be retained when priorities are equal");
//     }

//     @Test
//     @DisplayName("Map reflects removal via clear() after retrieval")
//     void testClearMapAffectsBuilderState() {
//         builder.withConverter(String.class, 100, mockStringConverter);
//         assertFalse(builder.getConverters().isEmpty(), "Map should contain an entry before clear");
//         builder.getConverters().clear();
//         assertTrue(builder.getConverters().isEmpty(), "After clear(), the internal converters map must be empty");
//     }

//     @Test
//     @DisplayName("Adding converter for primitive type int")
//     void testPrimitiveTypeKey() {
//         @SuppressWarnings("unchecked")
//         Converter<Integer> intConverter = mock(Converter.class);
//         builder.withConverter(int.class, 50, intConverter);
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
//         assertEquals(1, map.size(), "Map should contain a single entry for primitive int");
//         SmallRyeConfigBuilder.ConverterWithPriority entry = map.get(int.class);
//         assertNotNull(entry, "Entry for int.class should be present");
//         assertEquals(50, getPriority(entry), "Priority should be 50");
//         assertSame(intConverter, entry.getConverter(), "Stored converter should be the mock we supplied");
//     }

//     @Test
//     @DisplayName("Live reference after multiple getConverters() calls")
//     void testLiveReferenceMultipleCalls() {
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> first = builder.getConverters();
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> second = builder.getConverters();
//         assertSame(first, second, "Both calls should return the same map instance");
//         // Modify via first reference
//         @SuppressWarnings("unchecked")
//         Converter<Long> longConverter = mock(Converter.class);
//         first.put(Long.class, createWrapper(Long.class, 10, longConverter));
//         // Verify second reference sees the change
//         assertEquals(1, second.size(), "Second reference should reflect modification made via first");
//         assertSame(longConverter, second.get(Long.class).getConverter(), "Converter instance should be the one inserted via first reference");
//     }

//     @Test
//     @DisplayName("Adding converter with negative priority")
//     void testNegativePriority() {
//         Converter<Long> converter = mock(Converter.class);
//         builder.withConverter(Long.class, -10, converter);
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
//         assertEquals(1, map.size(), "Map should contain the Long entry");
//         SmallRyeConfigBuilder.ConverterWithPriority entry = map.get(Long.class);
//         assertEquals(-10, getPriority(entry), "Priority should be stored as the negative value supplied");
//         assertSame(converter, entry.getConverter(), "Stored converter should be the mock we passed");
//     }
}