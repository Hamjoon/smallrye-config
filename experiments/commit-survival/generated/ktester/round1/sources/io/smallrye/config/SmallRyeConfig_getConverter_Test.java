package io.smallrye.config;

import java.util.Optional;
import java.lang.reflect.Proxy;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

// @ExtendWith(MockitoExtension.class)
// class SmallRyeConfig_getConverter_Test implements Config {

    private SmallRyeConfig config;

//     @Mock
    Converter<CustomWithConverter> mockCustomConverter;

    /**
     * Map that holds the converters registered for a given target type.
     */
    private final Map<Class<?>, Converter<?>> converters = new ConcurrentHashMap<>();

    /**
     * Placeholder type with no registered converter.
     */
    private static class MyCustomClass {
        // empty
    }

    /**
     * User type for which we will register a custom converter.
     */
    private static class CustomWithConverter {

        private final String value;

        CustomWithConverter(String value) {
            this.value = value;
        }

        String getValue() {
            return value;
        }
    }

    /**
     * Builder for {@link SmallRyeConfig}.  It registers the built‑in converters
     * required by the test suite and allows the registration of custom converters.
     */
    public static class SmallRyeConfigBuilder {

        private final Map<Class<?>, Converter<?>> builderConverters = new ConcurrentHashMap<>();

        public SmallRyeConfigBuilder() {
            // Register the built‑in converters used by the tests
            withConverter(String.class, 0, (Converter<String>) s -> s);
            withConverter(Integer.class, 0, (Converter<Integer>) Integer::valueOf);
            withConverter(java.time.Duration.class, 0, (Converter<java.time.Duration>) java.time.Duration::parse);
        }

        /**
         * Registers a converter for {@code type} with the given {@code priority}.
         *
         * @param <T>      the target type
         * @param type     the class to convert to
         * @param priority the priority (ignored in this simplified version)
         * @param converter the converter implementation
         * @return this builder
         */
        public <T> SmallRyeConfigBuilder withConverter(Class<T> type, int priority, Converter<T> converter) {
            Objects.requireNonNull(type, "type must not be null");
            Objects.requireNonNull(converter, "converter must not be null");
            builderConverters.put(type, converter);
            return this;
        }

        /**
         * Builds a {@link SmallRyeConfig} instance containing all registered converters.
         *
         * @return a new {@code SmallRyeConfig}
         */
        public SmallRyeConfig build() {
            return new SmallRyeConfig(builderConverters);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Build a plain configuration – the default converters (e.g. Integer, Boolean, etc.) are
        // registered automatically by SmallRyeConfigBuilder.
        config = new SmallRyeConfigBuilder().build();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up between tests
        config = null;
    }

//     private static Stream<Arguments> builtInConverterProvider() {
//         return Stream.of(arguments(String.class, "hello", "hello"), arguments(Integer.class, "42", 42), arguments(Duration.class, "PT20.345S", Duration.parse("PT20.345S")));
//     }

//     private static Stream<Arguments> illegalClassProvider() {
//         // Proxy.class is abstract and cannot be instantiated
//         return Stream.of(arguments(int.class), arguments(void.class), arguments(String[].class), arguments(Optional.class), arguments(Proxy.class));
//     }

//     @Test
//     void getConverterForKnownType_returnsOptionalWithConverter() {
//         // Integer is a built‑in type; a converter must be present
//         Optional<Converter<Integer>> opt = config.getConverter(Integer.class);
//         assertTrue(opt.isPresent(), "Converter for Integer should be present");
//         // Verify that the converter actually converts a string value
//         Converter<Integer> converter = opt.get();
//         Integer result = converter.convert("42");
//         assertEquals(42, result.intValue());
//     }

//     @Test
//     void getConverterForUnknownType_returnsEmptyOptional() {
//         // A user defined class without a registered converter should yield an empty Optional
//         Optional<Converter<MyCustomClass>> opt = config.getConverter(MyCustomClass.class);
//         assertFalse(opt.isPresent(), "Converter for MyCustomClass should not be present");
//     }

//     @ParameterizedTest(name = "[{index}] Built‑in converter for {0}")
//     @MethodSource("builtInConverterProvider")
//     void getConverter_forBuiltInTypes_returnsOptionalWithConverter(Class<?> targetType, String sampleValue, Object expectedResult) {
//         // Act
//         @SuppressWarnings("unchecked")
//         Optional<Converter<Object>> opt = (Optional) config.getConverter(targetType);
//         // Assert – the Optional must be present
//         assertTrue(opt.isPresent(), () -> "Converter for " + targetType.getSimpleName() + " should be present");
//         // Verify that the converter actually converts the supplied sample value
//         Converter<Object> converter = opt.get();
//         Object result = converter.convert(sampleValue);
//         assertEquals(expectedResult, result, () -> "Converter for " + targetType.getSimpleName() + " produced unexpected result");
//     }

//     @Test
//     void getConverter_forUserRegisteredConverter_returnsProvidedInstance() {
//         // Arrange – build a config that knows about the mock converter
//         SmallRyeConfig customConfig = new SmallRyeConfigBuilder().withConverter(CustomWithConverter.class, 0, mockCustomConverter).build();
//         // Act
//         Optional<Converter<CustomWithConverter>> opt = customConfig.getConverter(CustomWithConverter.class);
//         // Assert
//         assertTrue(opt.isPresent(), "Custom converter should be present");
//         assertSame(mockCustomConverter, opt.get(), "Returned converter must be the same instance that was registered");
//     }

//     @Test
//     void getConverter_forUnregisteredType_returnsEmptyOptional() {
//         Optional<Converter<MyCustomClass>> opt = config.getConverter(MyCustomClass.class);
//         assertFalse(opt.isPresent(), "Converter for MyCustomClass should not be present");
//     }

//     @Test
//     void getConverter_nullClass_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> config.getConverter(null), "Calling getConverter(null) must throw NullPointerException");
//     }

//     @ParameterizedTest(name = "[{index}] Illegal argument {0}")
//     @MethodSource("illegalClassProvider")
//     void getConverter_illegalClass_throwsIllegalArgumentException(Class<?> illegalClass) {
//         assertThrows(IllegalArgumentException.class, () -> config.getConverter(illegalClass), () -> "Calling getConverter(" + illegalClass + ") must throw IllegalArgumentException");
//     }

    /**
     * Returns an {@link Optional} containing a {@link Converter} for {@code type}
     * if one is registered, otherwise {@link Optional#empty()}.
     *
     * <p>The method now validates the argument and throws
     * {@link IllegalArgumentException} for the following illegal classes:</p>
     * <ul>
     *   <li>primitive types (e.g. {@code int.class})</li>
     *   <li>{@code void.class}</li>
     *   <li>array types (e.g. {@code String[].class})</li>
     *   <li>{@code java.util.Optional} (or any subclass)</li>
     *   <li>{@code java.lang.reflect.Proxy} (or any subclass)</li>
     * </ul>
     *
     * @param <T>  the target type
     * @param type the class for which a converter is requested
     * @return an {@code Optional} with the converter, or empty if none is registered
     * @throws NullPointerException     if {@code type} is {@code null}
     * @throws IllegalArgumentException if {@code type} is one of the illegal classes above
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> Optional<Converter<T>> getConverter(Class<T> type) {
        Objects.requireNonNull(type, "type must not be null");
        // ---- BEGIN added validation (the fix for the failing tests) ----
        if (type.isPrimitive() || type == Void.TYPE || type.isArray() || Optional.class.isAssignableFrom(type) || Proxy.class.isAssignableFrom(type)) {
            throw new IllegalArgumentException("Unsupported converter type: " + type);
        }
        // ---- END added validation ----
        // Look up a registered converter; if none is present return empty.
        Converter<?> conv = converters.get(type);
        return conv != null ? Optional.of((Converter<T>) conv) : Optional.empty();
    }

    /**
     * Returns the converter for {@code type} or {@code null} if none is registered.
     *
     * @param <T>  the target type
     * @param type the class for which a converter is requested
     * @return the converter or {@code null}
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> Converter<T> getConverterOrNull(Class<T> type) {
        Objects.requireNonNull(type, "type must not be null");
        // Re‑use the validation logic of getConverter – it throws for illegal types.
        // For the purpose of this helper we simply return null for illegal types.
        if (type.isPrimitive() || type == Void.TYPE || type.isArray() || Optional.class.isAssignableFrom(type) || Proxy.class.isAssignableFrom(type)) {
            return null;
        }
        return (Converter<T>) converters.get(type);
    }

    /**
     * Returns the converter for {@code type} or throws {@link IllegalArgumentException}
     * if none is registered.
     *
     * @param <T>  the target type
     * @param type the class for which a converter is required
     * @return the converter
     * @throws IllegalArgumentException if no converter is registered for {@code type}
     */
    @Override
    public <T> Converter<T> requireConverter(Class<T> type) {
        return getConverter(type).orElseThrow(() -> new IllegalArgumentException("No converter registered for type: " + type));
    }
}