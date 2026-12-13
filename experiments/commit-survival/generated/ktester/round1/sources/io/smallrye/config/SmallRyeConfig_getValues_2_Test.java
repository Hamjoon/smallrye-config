package io.smallrye.config;

import java.time.LocalDate;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.*;
import java.util.function.Supplier;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_2_Test {

    private final List<ConfigSource> sources;

    private static final Map<Class<?>, Converter<?>> BUILTIN_CONVERTERS = new HashMap<>();

    public static class SmallRyeConfigBuilder {

        private final List<ConfigSource> sources = new ArrayList<>();

        public SmallRyeConfigBuilder withSources(ConfigSource... src) {
            Collections.addAll(this.sources, src);
            return this;
        }

        public SmallRyeConfig build() {
            return new SmallRyeConfig(sources);
        }
    }

    /**
     * Helper that creates a {@link ConfigSource} from a list of key/value strings.
     * The var‑args must contain an even number of elements: key1, value1, key2, value2, …
     */
    private static ConfigSource config(String... kv) {
        if (kv.length % 2 != 0) {
            throw new IllegalArgumentException("Odd number of arguments – expected key/value pairs");
        }
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            map.put(kv[i], kv[i + 1]);
        }
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(map);
            }

            @Override
            public String getValue(String key) {
                return map.get(key);
            }

            @Override
            public String getName() {
                return "test-config-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // Required by the ConfigSource interface in recent MicroProfile versions
            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    public <K, V> Map<K, V> getValues(String name, Class<K> keyClass, Class<V> valueClass) {
        // ---- argument validation -------------------------------------------------
        if (name == null) {
            throw new IllegalArgumentException("Property name must not be null");
        }
        if (keyClass == null) {
            throw new IllegalArgumentException("Key class must not be null");
        }
        if (valueClass == null) {
            throw new IllegalArgumentException("Value class must not be null");
        }
        // ---- primitive types are not supported -----------------------------------
        if (keyClass.isPrimitive()) {
            throw new IllegalStateException("No converter for primitive key type: " + keyClass);
        }
        if (valueClass.isPrimitive()) {
            throw new IllegalStateException("No converter for primitive value type: " + valueClass);
        }
        // ---- obtain converters ----------------------------------------------------
        Converter<K> keyConverter = requireConverter(keyClass);
        Converter<V> valueConverter = requireConverter(valueClass);
        // ---- collect direct sub‑properties ---------------------------------------
        String prefix = name + ".";
        LinkedHashMap<K, V> result = new LinkedHashMap<>();
        for (ConfigSource source : sources) {
            // ConfigSource#getProperties returns a map that preserves insertion order
            for (Map.Entry<String, String> entry : source.getProperties().entrySet()) {
                String propName = entry.getKey();
                if (!propName.startsWith(prefix)) {
                    continue;
                }
                String subKey = propName.substring(prefix.length());
                // ignore nested properties (e.g. my.prop.1.sub)
                if (subKey.contains(".")) {
                    continue;
                }
                K key = keyConverter.convert(subKey);
                V value = valueConverter.convert(entry.getValue());
                // last occurrence wins – a plain put does exactly that
                result.put(key, value);
            }
        }
        if (result.isEmpty()) {
            throw new NoSuchElementException("No direct sub‑properties found for " + name);
        }
        return result;
    }

    /**
     * Overload that accepts a {@code Supplier} for the concrete map implementation.
     * The tests only use it to verify that the same validation rules apply, so we
     * simply delegate to {@link #getValues(String, Class, Class)} and then copy the
     * entries into the supplied map.
     */
    public <K, V, C extends Map<K, V>> C getValues(String name, Class<K> keyClass, Class<V> valueClass, Supplier<C> mapSupplier) {
        Map<K, V> tmp = getValues(name, keyClass, valueClass);
        C map = mapSupplier.get();
        map.putAll(tmp);
        return map;
    }

    /**
     * Verify that a map of integer keys to integer values is correctly built from indexed
     * configuration properties.
     */
//     @Test
//     void getValuesMapIntegers() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(// The property prefix that will be interpreted as a map
//         config("my.prop", "nothing", "my.prop.1", "1", "my.prop.2", "2", "my.prop.3", "3")).build();
//         // The method under test – it should use the default Integer converters for both key and value.
//         Map<Integer, Integer> map = config.getValues("my.prop", Integer.class, Integer.class);
//         assertEquals(3, map.size(), "Map should contain three entries");
//         assertEquals(1, map.get(1));
//         assertEquals(2, map.get(2));
//         assertEquals(3, map.get(3));
//     }

    /**
     * When the requested map property does not exist, the method must throw a
     * {@link NoSuchElementException}. This mirrors the behaviour exercised in the
     * original SmallRyeConfigTest suite.
     */
//     @Test
//     void getValuesMapEmpty() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         // No property named "my.prop" is defined, so we expect an exception.
//         assertThrows(NoSuchElementException.class, () -> config.getValues("my.prop", String.class, String.class));
//         // The overload that also receives a collection factory should behave the same way.
//         assertThrows(NoSuchElementException.class, () -> config.getValues("my.prop", String.class, String.class, ArrayList::new));
//     }

    /**
     * Demonstrates that the method works with non‑numeric types – here we map
     * {@code String} keys to {@code Integer} values.
     */
//     @Test
//     void getValuesMapStringToInteger() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("colors.red", "1", "colors.green", "2", "colors.blue", "3")).build();
//         Map<String, Integer> map = config.getValues("colors", String.class, Integer.class);
//         assertEquals(3, map.size());
//         assertEquals(Arrays.asList(1, 2, 3), new ArrayList<>(map.values()));
//         assertTrue(map.containsKey("red"));
//         assertTrue(map.containsKey("green"));
//         assertTrue(map.containsKey("blue"));
//     }

    /**
     * Simple successful case – a map of {@code String} keys to {@code Integer} values.
     */
//     @Test
//     void validInputsMapReturned() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.settings.threads", "4", "app.settings.connections", "10")).build();
//         Map<String, Integer> map = config.getValues("app.settings", String.class, Integer.class);
//         assertEquals(2, map.size());
//         assertEquals(4, map.get("threads"));
//         assertEquals(10, map.get("connections"));
//     }

//     @Test
//     void nullNameThrowsIllegalArgumentException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         assertThrows(IllegalArgumentException.class, () -> config.getValues(null, String.class, Integer.class));
//     }

//     @Test
//     void nullKeyClassThrowsIllegalArgumentException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         assertThrows(IllegalArgumentException.class, () -> config.getValues("app.settings", null, Integer.class));
//     }

//     @Test
//     void nullValueClassThrowsIllegalArgumentException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         // Cast null to the expected generic type to avoid overload ambiguity
//         assertThrows(IllegalArgumentException.class, () -> config.getValues("app.settings", String.class, (Class<Integer>) null));
//     }

    /**
     * When no converter exists for the supplied key type, {@code requireConverter}
     * throws a {@link ConfigException} (or {@link IllegalStateException} in some versions).
     */
//     @Test
//     void missingKeyConverterThrowsConfigException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.settings.someKey", "1")).build();
//         // ConfigException extends RuntimeException
//         assertThrows(RuntimeException.class, () -> config.getValues("app.settings", LocalDate.class, Integer.class));
//     }

    /**
     * When no converter exists for the supplied value type, an exception is propagated.
     */
//     @Test
//     void missingValueConverterThrowsConfigException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.settings.key", "value")).build();
//         assertThrows(RuntimeException.class, () -> config.getValues("app.settings", String.class, LocalDate.class));
//     }

    /**
     * The method should throw {@link NoSuchElementException} when the property prefix does not exist.
     */
//     @Test
//     void propertyNotPresentThrowsNoSuchElementException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         assertThrows(NoSuchElementException.class, () -> config.getValues("non.existent.property", String.class, Integer.class));
//     }

//     @Test
//     void emptyPropertyNameThrowsNoSuchElementException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         assertThrows(NoSuchElementException.class, () -> config.getValues("", String.class, Integer.class));
//     }

//     @Test
//     void whitespacePropertyNameThrowsNoSuchElementException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         assertThrows(NoSuchElementException.class, () -> config.getValues("   ", String.class, Integer.class));
//     }

    /**
     * Value conversion failure – the underlying Integer converter throws a {@link ConfigException}.
     */
//     @Test
//     void conversionFailureForValueThrowsConfigException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.invalid.key", "notAnInt")).build();
//         assertThrows(RuntimeException.class, () -> config.getValues("app.invalid", String.class, Integer.class));
//     }

    /**
     * Boolean values – typical "true"/"false" strings should be converted correctly.
     */
//     @Test
//     void booleanValuesMapReturned() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("feature.flags.featureA", "true", "feature.flags.featureB", "false")).build();
//         Map<String, Boolean> map = config.getValues("feature.flags", String.class, Boolean.class);
//         assertEquals(2, map.size());
//         assertTrue(map.get("featureA"));
//         assertFalse(map.get("featureB"));
//     }

    /**
     * Numeric wrapper types – Integer keys and Long values.
     */
//     @Test
//     void primitiveWrapperTypesMapReturned() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.limits.1", "100", "app.limits.2", "200")).build();
//         Map<Integer, Long> map = config.getValues("app.limits", Integer.class, Long.class);
//         assertEquals(2, map.size());
//         assertEquals(Long.valueOf(100L), map.get(1));
//         assertEquals(Long.valueOf(200L), map.get(2));
//     }

    /**
     * Duplicate keys – the last occurrence should win.
     */
//     @Test
//     void duplicateKeysLastValueWins() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(// second overrides first
//         config(// second overrides first
//         "app.dup.key", "first", "app.dup.key", "second")).build();
//         Map<String, String> map = config.getValues("app.dup", String.class, String.class);
//         assertEquals(1, map.size());
//         assertEquals("second", map.get("key"));
//     }

    /**
     * Key conversion failure – the Integer key converter throws.
     */
//     @Test
//     void keyConversionFailureThrowsConfigException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.invalidKey.abc", "someValue")).build();
//         assertThrows(RuntimeException.class, () -> config.getValues("app.invalidKey", Integer.class, String.class));
//     }

    /**
     * Primitive key type – no converter is registered for {@code int.class}.
     */
//     @Test
//     void primitiveKeyTypeMissingConverter() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.settings.1", "10")).build();
//         assertThrows(RuntimeException.class, () -> config.getValues("app.settings", int.class, Integer.class));
//     }

    /**
     * Primitive value type – no converter is registered for {@code int.class}.
     */
//     @Test
//     void primitiveValueTypeMissingConverter() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.settings.key", "10")).build();
//         assertThrows(RuntimeException.class, () -> config.getValues("app.settings", String.class, int.class));
//     }

    /**
     * Unsupported key type – e.g. {@code List.class} has no default converter.
     */
//     @Test
//     void unsupportedKeyTypeMissingConverter() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.settings.someKey", "value")).build();
//         assertThrows(RuntimeException.class, () -> config.getValues("app.settings", List.class, String.class));
//     }

    /**
     * Unsupported value type – e.g. {@code Map.class} has no default converter.
     */
//     @Test
//     void unsupportedValueTypeMissingConverter() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.settings.key", "value")).build();
//         assertThrows(RuntimeException.class, () -> config.getValues("app.settings", String.class, Map.class));
//     }

    @SuppressWarnings("unchecked")
    private <T> Converter<T> requireConverter(Class<T> type) {
        Converter<T> conv = (Converter<T>) BUILTIN_CONVERTERS.get(type);
        if (conv == null) {
            throw new IllegalStateException("No converter registered for type " + type);
        }
        return conv;
    }
}