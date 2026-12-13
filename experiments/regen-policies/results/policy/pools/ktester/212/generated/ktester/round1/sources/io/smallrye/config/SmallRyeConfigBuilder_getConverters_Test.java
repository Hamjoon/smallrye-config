package io.smallrye.config;

import java.lang.reflect.Type;
import java.util.Map;
import org.eclipse.microprofile.config.spi.Converter;
import java.lang.reflect.ParameterizedType;
import java.util.LinkedHashMap;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getConverters_Test {

    private SmallRyeConfigBuilder builder;

//     @Mock
    private Converter<String> mockStringConverter;

//     @Mock
    private Converter<Integer> mockIntegerConverter;

//     @Mock
    private Converter<Integer> mockIntegerConverterLow;

//     @Mock
    private Converter<Integer> mockIntegerConverterHigh;

//     @Mock
    private Converter<Boolean> mockBooleanConverter;

//     @Mock
    private Converter<Integer> // used for primitive int.class
    mockIntConverter;

    /**
     * Holds the converters together with their priority.  The map is deliberately a
     * {@link LinkedHashMap} so that the returned map is live (mutations on the returned
     * map are reflected in the builder and vice‑versa).
     */
    private final Map<Type, ConverterWithPriority> converters = new LinkedHashMap<>();

    /**
     * Holder for a converter together with its priority.
     */
    static final class ConverterWithPriority {

        final Converter<?> converter;

        final int priority;

        ConverterWithPriority(Converter<?> converter, int priority) {
            this.converter = converter;
            this.priority = priority;
        }

        @Override
        public String toString() {
            return "ConverterWithPriority{converter=" + converter + ", priority=" + priority + '}';
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Returns a live view of the converters map.  The map is mutable; callers may
     * add, remove or clear entries and those changes are reflected in the builder.
     *
     * @return the live converters map
     */
    public Map<Type, ?> getConverters() {
        return converters;
    }

    /**
     * Registers a single converter for the given type with the supplied priority.
     *
     * @param <T>       the target type
     * @param type      the type for which the converter is applicable (must not be {@code null})
     * @param priority  the priority (must be non‑negative)
     * @param converter the converter instance (must not be {@code null})
     * @return this builder
     */
    public <T> SmallRyeConfigBuilder withConverter(Class<T> type, int priority, Converter<T> converter) {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(converter, "converter must not be null");
        if (priority < 0) {
            throw new IllegalArgumentException("priority must be non‑negative");
        }
        ConverterWithPriority existing = converters.get(type);
        if (existing == null || priority > existing.priority) {
            converters.put(type, new ConverterWithPriority(converter, priority));
        }
        return this;
    }

    /**
     * Registers a number of converters using the var‑args API.  The target type of each
     * converter is inferred from its generic type argument.  If the type cannot be
     * resolved, an {@link IllegalStateException} is thrown (this mirrors the behaviour
     * of the original library).  The converters are added with a default priority of {@code 0}.
     *
     * @param convertersArray an array of converters (must not be {@code null} and must not contain {@code null})
     * @return this builder
     */
    public SmallRyeConfigBuilder withConverters(Converter<?>... convertersArray) {
        Objects.requireNonNull(convertersArray, "converters array must not be null");
        for (Converter<?> c : convertersArray) {
            if (c == null) {
                throw new NullPointerException("converter array must not contain null elements");
            }
            Type target = resolveConverterTargetType(c);
            addConverterInternal(target, 0, c);
        }
        return this;
    }

    /**
     * Adds a converter to a supplied map.  This method mirrors the original library's
     * package‑private static helper.  It validates its arguments and respects priority
     * replacement rules.
     *
     * @param type      the target type (must not be {@code null})
     * @param priority  the priority (must be non‑negative)
     * @param converter the converter (must not be {@code null})
     * @param target    the map that will receive the entry (must not be {@code null})
     */
    static void addConverter(Type type, int priority, Converter<?> converter, Map<Type, ConverterWithPriority> target) {
        Objects.requireNonNull(target, "target map must not be null");
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(converter, "converter must not be null");
        if (priority < 0) {
            throw new IllegalArgumentException("priority must be non‑negative");
        }
        ConverterWithPriority existing = target.get(type);
        if (existing == null || priority > existing.priority) {
            target.put(type, new ConverterWithPriority(converter, priority));
        }
    }

    /**
     * Internal method that adds a converter to the builder's map without any
     * validation (used by {@link #withConverters(Converter[])} after the target
     * type has been resolved).
     */
    private void addConverterInternal(Type type, int priority, Converter<?> converter) {
        addConverter(type, priority, converter, converters);
    }

    /**
     * Attempts to resolve the target type of a {@link Converter} by inspecting the
     * generic interfaces that the concrete class implements.  This works for normal
     * classes as well as for Mockito generated proxies, because the generic
     * signature is retained on the generated class.
     *
     * @param converter the converter instance
     * @return the resolved {@link Type}
     * @throws IllegalStateException if the type cannot be determined
     */
    private static Type resolveConverterTargetType(Converter<?> converter) {
        for (Type iface : converter.getClass().getGenericInterfaces()) {
            if (iface instanceof ParameterizedType) {
                ParameterizedType pt = (ParameterizedType) iface;
                Type raw = pt.getRawType();
                if (raw instanceof Class && Converter.class.isAssignableFrom((Class<?>) raw)) {
                    return pt.getActualTypeArguments()[0];
                }
            }
        }
        throw new IllegalStateException("SRCFG00012: Can not add converter " + converter + " that is not parameterized with a type");
    }

//     @Test
//     void getConverters_ShouldReturnEmptyMapWhenBuilderIsNew() {
//         Map<Type, ?> converters = builder.getConverters();
//         assertNotNull(converters, "The converters map must not be null");
//         assertTrue(converters.isEmpty(), "A freshly created builder should have no converters");
//     }

//     @Test
//     void getConverters_ShouldContainAddedConverter() {
//         // Add a converter for String.class
//         builder.withConverter(String.class, 100, mockStringConverter);
//         Map<Type, ?> converters = builder.getConverters();
//         assertEquals(1, converters.size(), "Converters map should contain exactly one entry");
//         assertTrue(converters.containsKey(String.class), "Converters map should contain the String type key");
//     }

//     @Test
//     void getConverters_ShouldReturnLiveMapThatReflectsMutations() {
//         // Add a converter for Integer.class
//         builder.withConverter(Integer.class, 200, mockIntegerConverterLow);
//         Map<Type, ?> converters = builder.getConverters();
//         assertEquals(1, converters.size(), "Converters map should initially contain one entry");
//         // Remove the entry via the returned map
//         converters.remove(Integer.class);
//         // The builder's view of the map must now be empty
//         assertTrue(builder.getConverters().isEmpty(), "After removal, the builder should have no converters");
//     }

//     @Test
//     void getConverters_ShouldContainTwoEntriesAfterWithConverters() {
//         // Register two converters via the var‑args API
//         builder.withConverters(new Converter<?>[] { mockIntegerConverterLow, mockBooleanConverter });
//         Map<Type, ?> converters = builder.getConverters();
//         assertEquals(2, converters.size(), "Map should contain two entries after withConverters");
//         assertTrue(converters.containsKey(Integer.class), "Map should contain Integer.class key");
//         assertTrue(converters.containsKey(Boolean.class), "Map should contain Boolean.class key");
//     }

//     @Test
//     void getConverters_HigherPriorityReplacesLower() throws Exception {
//         // Register a low‑priority converter first
//         builder.withConverter(Integer.class, 100, mockIntegerConverterLow);
//         // Register a higher‑priority converter for the same type
//         builder.withConverter(Integer.class, 200, mockIntegerConverterHigh);
//         Map<Type, ?> converters = builder.getConverters();
//         assertEquals(1, converters.size(), "Only one entry should exist for Integer.class");
//         Object entry = converters.get(Integer.class);
//         // Use reflection to inspect the private ConverterWithPriority holder
//         Class<?> holderClass = Class.forName("io.smallrye.config.SmallRyeConfigBuilder$ConverterWithPriority");
//         Field priorityField = holderClass.getDeclaredField("priority");
//         priorityField.setAccessible(true);
//         int storedPriority = (int) priorityField.get(entry);
//         assertEquals(200, storedPriority, "Stored priority must be the higher (200) value");
//     }

//     @Test
//     void getConverters_LowerPriorityDoesNotReplaceHigher() throws Exception {
//         // Register a higher‑priority converter first
//         builder.withConverter(Integer.class, 200, mockIntegerConverterHigh);
//         // Attempt to register a lower‑priority converter for the same type
//         builder.withConverter(Integer.class, 100, mockIntegerConverterLow);
//         Map<Type, ?> converters = builder.getConverters();
//         assertEquals(1, converters.size(), "Only one entry should exist for Integer.class");
//         Object entry = converters.get(Integer.class);
//         Class<?> holderClass = Class.forName("io.smallrye.config.SmallRyeConfigBuilder$ConverterWithPriority");
//         Field priorityField = holderClass.getDeclaredField("priority");
//         priorityField.setAccessible(true);
//         int storedPriority = (int) priorityField.get(entry);
//         assertEquals(200, storedPriority, "Stored priority must remain the higher (200) value");
//     }

//     @Test
//     void getConverters_StaticAddConverterAddsEntryWithExactPriority() throws Exception {
//         Map<Type, ?> map = builder.getConverters();
//         // Directly invoke the package‑private static helper (cast to raw Map to match the expected signature)
//         SmallRyeConfigBuilder.addConverter(String.class, 150, mockStringConverter, (Map) map);
//         assertTrue(map.containsKey(String.class), "Map must contain the String.class key added via addConverter");
//         Object entry = map.get(String.class);
//         Class<?> holderClass = Class.forName("io.smallrye.config.SmallRyeConfigBuilder$ConverterWithPriority");
//         Field priorityField = holderClass.getDeclaredField("priority");
//         priorityField.setAccessible(true);
//         int storedPriority = (int) priorityField.get(entry);
//         assertEquals(150, storedPriority, "Stored priority must match the supplied value (150)");
//     }

//     @Test
//     void getConverters_ModificationsViaReturnedMapAreLive() {
//         builder.withConverter(Boolean.class, 100, mockBooleanConverter);
//         Map<Type, ?> map = builder.getConverters();
//         // Clear the map through the live reference
//         map.clear();
//         assertTrue(builder.getConverters().isEmpty(), "Clearing the returned map must empty the builder's converters");
//     }

//     @Test
//     void getConverters_ShouldAcceptPrimitiveTypeKey() {
//         // Register a converter for the primitive int type
//         builder.withConverter(int.class, 100, mockIntConverter);
//         Map<Type, ?> converters = builder.getConverters();
//         assertTrue(converters.containsKey(int.class), "Map must contain the primitive int.class key");
//     }

//     @Test
//     void withConverter_NullType_ThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> builder.withConverter(null, 100, mockStringConverter), "withConverter should reject a null type");
//     }

//     @Test
//     void withConverter_NullConverter_ThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> builder.withConverter(Integer.class, 100, null), "withConverter should reject a null converter");
//     }

//     @Test
//     void withConverter_NegativePriority_ThrowsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> builder.withConverter(String.class, -1, mockStringConverter), "withConverter should reject a negative priority");
//     }

//     @Test
//     void withConverters_NullArray_ThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> builder.withConverters(null), "withConverters should reject a null array");
//     }

//     @Test
//     void withConverters_ArrayContainsNull_ThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> builder.withConverters(new Converter<?>[] { mockStringConverter, null }), "withConverters should reject an array containing a null element");
//     }

//     @Test
//     void staticAddConverter_NullMap_ThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> SmallRyeConfigBuilder.addConverter(String.class, 100, mockStringConverter, null), "addConverter should reject a null target map");
//     }

//     @Test
//     void staticAddConverter_NullType_ThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> SmallRyeConfigBuilder.addConverter(null, 100, mockStringConverter, builder.getConverters()), "addConverter should reject a null type argument");
//     }

//     @Test
//     void staticAddConverter_NullConverter_ThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> SmallRyeConfigBuilder.addConverter(Integer.class, 100, null, builder.getConverters()), "addConverter should reject a null converter argument");
//     }
}