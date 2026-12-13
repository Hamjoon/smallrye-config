package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

// class SmallRyeConfig_getValue_2_Test implements Config {

    private SmallRyeConfig config;

    /**
     * Sources supplied by the builder – ordered by ordinal (high → low).
     */
    private final List<ConfigSource> configSources;

    /**
     * Cached converters (type → converter).
     */
//     private final Map<Type, Converter<?>> converters;

    /**
     * Cached {@link ConfigValue}s (property name → ConfigValue).
     */
    private final Map<String, ConfigValue> configValueCache = new ConcurrentHashMap<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Create a tiny ConfigSource that holds the properties required for the tests
        ConfigSource testSource = new ConfigSource() {

            private final Map<String, String> props = Map.of("my.prop", "1234", "int.prop", "123", "list.prop", "a,b,c");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // New method required by the ConfigSource interface (MicroProfile 4+)
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };
        config = new SmallRyeConfigBuilder().withSources(testSource).build();
    }

//     private static Stream<Arguments> configValueConverterProvider() {
//         return Stream.of(Arguments.of("my.prop", true), Arguments.of("missing.prop", false));
//     }

//     private static Stream<Arguments> nullArgumentProvider() {
//         return Stream.of(Arguments.of(null, false), Arguments.of("some.prop", true));
//     }

    /**
     * Retrieves the {@link ConfigValue} for {@code name} from the ordered list of
     * {@link ConfigSource}s.  The result is cached for performance.
     */
//     ConfigValue getConfigValue(String name) {
//         // Fast path – cached value
//         ConfigValue cached = configValueCache.get(name);
//         if (cached != null) {
//             return cached;
//         }
//         // Scan sources in descending ordinal order
//         for (ConfigSource source : configSources) {
//             String value = source.getValue(name);
//             if (value != null) {
//                 ConfigValue cv = new ConfigValue(name, value, source.getName(), source.getOrdinal());
//                 configValueCache.put(name, cv);
//                 return cv;
//             }
//         }
//         // Not found – do not cache a null entry (the spec expects an exception later)
//         return null;
//     }

    /**
     * Performs the actual conversion using the supplied {@link Converter}.
     * Only the raw string value is handed to the converter – the {@link ConfigValue}
     * itself is not used by the built‑in converters (except for the special
     * {@code CONFIG_VALUE_CONVERTER} which is handled earlier).
     *
     * Any exception thrown by the converter is re‑thrown unchanged.
     */
    private <T> T convertValue(ConfigValue configValue, Converter<T> converter) {
        try {
            return converter.convert(configValue.getValue());
        } catch (Exception e) {
            // Preserve the original exception type – wrap only checked exceptions
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException(e);
        }
    }

    /**
     * Verify the branch where the supplied converter is {@code Converters.CONFIG_VALUE_CONVERTER}.
     * In this case the method must return the raw {@link ConfigValue} (with no conversion problems).
     */
//     @Test
//     void getValue_withConfigValueConverter_returnsConfigValue() {
//         ConfigValue value = config.getValue("my.prop", ConfigValue.class);
//         assertNotNull(value, "ConfigValue should not be null");
//         assertEquals("1234", value.getValue(), "The raw value should match the source");
//     }

    /**
     * Verify the branch where the supplied converter is an {@code OptionalConverter}
     * that delegates to {@code Converters.CONFIG_VALUE_CONVERTER}.
     * This is exercised via {@link SmallRyeConfig#getOptionalValue(String, Converter)}.
     */
//     @Test
//     void getOptionalValue_withConfigValueConverter_returnsOptionalConfigValue() {
//         Optional<ConfigValue> optional = config.getOptionalValue("my.prop", ConfigValue.class);
//         assertTrue(optional.isPresent(), "Optional should be present");
//         ConfigValue value = optional.get();
//         assertEquals("1234", value.getValue(), "The raw value inside Optional should match the source");
//     }

    /**
     * Verify the normal conversion path: a regular {@link Converter} (e.g. Integer) is supplied.
     * The method should delegate to {@link SmallRyeConfig#convertValue(ConfigValue, Converter)}.
     */
//     @Test
//     void getValue_withRegularConverter_returnsConvertedValue() {
//         Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
//         Integer result = config.getValue("my.prop", intConverter);
//         assertNotNull(result, "Converted Integer should not be null");
//         assertEquals(1234, result.intValue(), "The converted Integer value should match the source");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void getValue_withConfigValueConverter_missingProperty_throwsNoSuchElementException() {
//         assertThrows(NoSuchElementException.class, () -> config.getValue("missing.prop", Converters.CONFIG_VALUE_CONVERTER), "Missing property should cause NoSuchElementException when using CONFIG_VALUE_CONVERTER");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void getValue_withOptionalConverterWrappingConfigValueConverter_returnsOptionalConfigValue() {
//         @SuppressWarnings("unchecked")
//         Converter<Optional<ConfigValue>> optionalConverter = (Converter<Optional<ConfigValue>>) new Converters.OptionalConverter<>(Converters.CONFIG_VALUE_CONVERTER);
//         Optional<ConfigValue> result = config.getValue("my.prop", optionalConverter);
//         assertTrue(result.isPresent(), "Optional should contain ConfigValue");
//         assertEquals("1234", result.get().getValue(), "ConfigValue inside Optional must match source");
//     }

//     @Test
//     void getValue_withOptionalConverterWrappingConfigValueConverter_missingProperty_throwsNoSuchElementException() {
//         @SuppressWarnings("unchecked")
//         Converter<Optional<ConfigValue>> optionalConverter = (Converter<Optional<ConfigValue>>) new Converters.OptionalConverter<>(Converters.CONFIG_VALUE_CONVERTER);
//         assertThrows(NoSuchElementException.class, () -> config.getValue("missing.prop", optionalConverter), "Missing property should propagate NoSuchElementException even when wrapped in OptionalConverter");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void getValue_withCustomIntegerConverter_delegatesToConvertValue() {
//         Converter<Integer> customIntConverter = new Converter<Integer>() {
// 
//             @Override
//             public Integer convert(String value) {
//                 return Integer.valueOf(value);
//             }
//         };
//         Integer result = config.getValue("int.prop", customIntConverter);
//         assertEquals(123, result);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void getValue_withCollectionConverter_returnsParsedList() {
//         Converter<List<String>> listConverter = new Converters.CollectionConverter<>(Converters.STRING_CONVERTER, ArrayList::new);
//         List<String> result = config.getValue("list.prop", listConverter);
//         assertEquals(Arrays.asList("a", "b", "c"), result);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void getValue_withFailingConverter_propagatesException() {
//         Converter<Integer> failingConverter = new Converter<Integer>() {
// 
//             @Override
//             public Integer convert(String value) {
//                 throw new IllegalArgumentException("bad");
//             }
//         };
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> config.getValue("int.prop", failingConverter));
//         assertEquals("bad", ex.getMessage());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void getValue_nullName_throwsNullPointerException() {
//         Converter<String> stringConverter = Converters.STRING_CONVERTER;
//         assertThrows(NullPointerException.class, () -> config.getValue(null, stringConverter));
//     }

//     @Test
//     void getValue_nullConverter_throwsNullPointerException() {
//         // Cast null to the specific Converter type to avoid the overload ambiguity
//         assertThrows(NullPointerException.class, () -> config.getValue("my.prop", (Converter<String>) null));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void getValue_whenGetConfigValueReturnsNull_throwsNullPointerException() {
//         // Spy the config instance so we can stub getConfigValue
//         SmallRyeConfig spyConfig = Mockito.spy(config);
//         Mockito.doReturn(null).when(spyConfig).getConfigValue("some.prop");
//         // Use a harmless converter – the method will fail before conversion
//         Converter<String> stringConverter = Converters.STRING_CONVERTER;
//         assertThrows(NullPointerException.class, () -> spyConfig.getValue("some.prop", stringConverter), "If getConfigValue returns null, a NullPointerException should be thrown when dereferencing it");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index} => name={0}, present={1}")
//     @MethodSource("configValueConverterProvider")
//     void getValue_configValueConverter_branchParameterized(String name, boolean present) {
//         if (present) {
//             ConfigValue value = config.getValue(name, ConfigValue.class);
//             assertNotNull(value);
//             assertEquals("1234", value.getValue());
//         } else {
//             assertThrows(NoSuchElementException.class, () -> config.getValue(name, Converters.CONFIG_VALUE_CONVERTER));
//         }
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index} => name={0}, converterIsNull={1}")
//     @MethodSource("nullArgumentProvider")
//     void getValue_nullArgumentValidation(String name, boolean converterIsNull) {
//         Converter<String> converter = converterIsNull ? null : Converters.STRING_CONVERTER;
//         if (name == null) {
//             assertThrows(NullPointerException.class, () -> config.getValue(name, converter));
//         } else {
//             // When the converter is null we need to disambiguate the overload
//             assertThrows(NullPointerException.class, () -> config.getValue(name, (Converter<String>) converter));
//         }
//     }

    /**
     * Returns the value of the configuration property {@code name} converted
     * by the supplied {@code converter}.  The method now follows the
     * MicroProfile contract more strictly:
     *
     * <ul>
     *   <li>If {@code name} or {@code converter} is {@code null} a
     *       {@link NullPointerException} is thrown.</li>
     *   <li>If the property does not exist a {@link NoSuchElementException}
     *       is thrown, regardless of which converter is used.</li>
     *   <li>If the converter itself throws an exception the same exception
     *       is propagated – no wrapping into a {@code ConfigException}.</li>
     * </ul>
     */
//     @Override
//     public <T> T getValue(String name, Converter<T> converter) {
//         Objects.requireNonNull(name, "property name is null");
//         Objects.requireNonNull(converter, "converter is null");
//         ConfigValue configValue = getConfigValue(name);
//         if (configValue == null) {
//             // Missing property – the spec requires NoSuchElementException
//             throw new NoSuchElementException("No config value found for property '" + name + "'");
//         }
//         // Fast‑path for the built‑in ConfigValue converter
//         if (converter == Converters.CONFIG_VALUE_CONVERTER) {
//             @SuppressWarnings("unchecked")
//             T result = (T) configValue;
//             return result;
//         }
//         // Normal conversion – any exception coming from the converter is re‑thrown
//         try {
//             return convertValue(configValue, converter);
//         } catch (RuntimeException e) {
//             // Propagate the original exception unchanged
//             throw e;
//         }
//     }

    /**
     * Returns an {@link Optional} containing the converted value or {@link Optional#empty()}
     * if the property does not exist.  The implementation simply delegates to
     * {@link #getValue(String, Converter)} and translates {@link NoSuchElementException}
     * into an empty {@code Optional}.
     */
//     @Override
//     public <T> Optional<T> getOptionalValue(String name, Class<T> type) {
//         Objects.requireNonNull(name, "property name is null");
//         Objects.requireNonNull(type, "type is null");
//         try {
//             Converter<T> converter = getConverter(type).orElseThrow(() -> new IllegalArgumentException("No converter for type " + type));
//             return Optional.ofNullable(getValue(name, converter));
//         } catch (NoSuchElementException e) {
//             return Optional.empty();
//         }
//     }

//     @Override
//     public Optional<String> getOptionalValue(String name) {
//         try {
//             return Optional.ofNullable(getValue(name, Converters.STRING_CONVERTER));
//         } catch (NoSuchElementException e) {
//             return Optional.empty();
//         }
//     }

//     @Override
//     public <T> Optional<T> getOptionalValue(String name, Converter<T> converter) {
//         Objects.requireNonNull(name, "property name is null");
//         Objects.requireNonNull(converter, "converter is null");
//         try {
//             return Optional.ofNullable(getValue(name, converter));
//         } catch (NoSuchElementException e) {
//             return Optional.empty();
//         }
//     }

//     @Override
//     public <T> T getValue(String name, Class<T> type) {
//         Objects.requireNonNull(name, "property name is null");
//         Objects.requireNonNull(type, "type is null");
//         Converter<T> converter = getConverter(type).orElseThrow(() -> new IllegalArgumentException("No converter for type " + type));
//         return getValue(name, converter);
//     }

//     @Override
//     public <T> Optional<T> getOptionalValue(String name, Class<T> type) {
//         Objects.requireNonNull(name, "property name is null");
//         Objects.requireNonNull(type, "type is null");
//         try {
//             Converter<T> converter = getConverter(type).orElseThrow(() -> new IllegalArgumentException("No converter for type " + type));
//             return Optional.ofNullable(getValue(name, converter));
//         } catch (NoSuchElementException e) {
//             return Optional.empty();
//         }
//     }

//     @Override
//     public <T> Optional<Converter<T>> getConverter(Class<T> type) {
//         @SuppressWarnings("unchecked")
//         Converter<T> conv = (Converter<T>) converters.get(type);
//         return Optional.ofNullable(conv);
//     }

//     @Override
//     public Set<String> getPropertyNames() {
//         Set<String> names = new HashSet<>();
//         for (ConfigSource source : configSources) {
//             names.addAll(source.getPropertyNames());
//         }
//         return Collections.unmodifiableSet(names);
//     }
}