package io.smallrye.config;

import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.config.ConfigValue;
import java.util.Collections;
import java.util.Set;
import org.eclipse.microprofile.config.spi.ConfigSource;

class SmallRyeConfig_getDefaultValues_Test implements ConfigSource {

    private SmallRyeConfigBuilder builder;

    private SmallRyeConfig config;

    private static final String NAME = "DefaultValuesConfigSource";

    /**
     * Defensive copy of the map supplied by the builder (never {@code null}).
     */
    private final Map<String, String> properties;

    /**
     * Minimal implementation of {@link ConfigValue} used by the tests.
     */
    final class SimpleConfigValue implements ConfigValue {

        private final String name;

        private final String value;

        private final String rawValue;

        private final String sourceName;

        private final int sourceOrdinal;

        SimpleConfigValue(String name, String value, String rawValue, String sourceName, int sourceOrdinal) {
            this.name = name;
            this.value = value;
            this.rawValue = rawValue;
            this.sourceName = sourceName;
            this.sourceOrdinal = sourceOrdinal;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getValue() {
            return value;
        }

        @Override
        public String getRawValue() {
            return rawValue;
        }

        @Override
        public String getSourceName() {
            return sourceName;
        }

        @Override
        public int getSourceOrdinal() {
            return sourceOrdinal;
        }
    }

    /**
     * Builder for {@link SmallRyeConfig}.  Only the features required by the unit‑tests
     * are implemented – notably handling of default values.
     */
    class SmallRyeConfigBuilder {

        private Map<String, String> defaultValues = Collections.emptyMap();

        /**
         * Supplies a map of default values.  The builder makes a defensive copy, so
         * later modifications of the supplied map do not affect the config.
         */
        SmallRyeConfigBuilder withDefaultValues(Map<String, String> defaults) {
            this.defaultValues = defaults == null ? Collections.emptyMap() : new HashMap<>(defaults);
            return this;
        }

        /**
         * Hook used by the test that subclasses the builder to return {@code null}.
         */
        Map<String, String> getDefaultValues() {
            return defaultValues;
        }

        SmallRyeConfig build() {
            return new SmallRyeConfig(this);
        }
    }

    /**
     * Very small subset of the real {@code SmallRyeConfig}.  It only supports the
     * operations exercised by the test suite.
     */
    class SmallRyeConfig {

        private final DefaultValuesConfigSource defaultValuesSource;

        SmallRyeConfig(SmallRyeConfigBuilder builder) {
            // The builder (or a subclass) may return {@code null}; the source deals with that.
            this.defaultValuesSource = new DefaultValuesConfigSource(builder.getDefaultValues());
        }

        /**
         * Returns the {@link DefaultValuesConfigSource} used by this config.
         */
        DefaultValuesConfigSource getDefaultValues() {
            return defaultValuesSource;
        }

        /**
         * Retrieves a configuration value and attempts to convert it to the requested type.
         * For the purpose of the tests only {@code String.class} is required.
         */
        @SuppressWarnings("unchecked")
        <T> T getValue(String name, Class<T> type) {
            String raw = defaultValuesSource.getValue(name);
            if (raw == null) {
                return null;
            }
            // The tests only request {@code String.class}, so a simple cast suffices.
            if (type == String.class) {
                return (T) raw;
            }
            throw new IllegalArgumentException("Unsupported conversion type: " + type);
        }

        /**
         * Returns a {@link ConfigValue} wrapper for the given property name, or {@code null}
         * if the property is not defined in any source.
         */
        ConfigValue getConfigValue(String name) {
            String raw = defaultValuesSource.getValue(name);
            if (raw == null) {
                return null;
            }
            return new SimpleConfigValue(name, raw, raw, defaultValuesSource.getName(), defaultValuesSource.getOrdinal());
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder and config for every test to avoid cross‑test interference
        builder = new SmallRyeConfigBuilder();
        config = builder.build();
    }

    /**
     * Adds or overwrites defaults after the config has been built.
     */
    void addDefaults(Map<String, String> more) {
        if (more == null || more.isEmpty()) {
            return;
        }
        // Ensure we have a mutable map – the constructor may have stored an immutable emptyMap.
        if (properties == Collections.emptyMap()) {
            // replace with a mutable copy
            ((HashMap<String, String>) this.properties).putAll(more);
        } else {
            this.properties.putAll(more);
        }
    }

//     @Test
//     void getDefaultValuesShouldReturnNonNullInstance() {
//         DefaultValuesConfigSource defaults = config.getDefaultValues();
//         assertNotNull(defaults, "getDefaultValues() must never return null");
//         // The returned object should be an instance of the expected class
//         assertInstanceOf(DefaultValuesConfigSource.class, defaults, "Returned object should be of type DefaultValuesConfigSource");
//     }

//     @Test
//     void addDefaultsAndRetrieveViaConfig() {
//         // Prepare a map with a default property
//         Map<String, String> defaultMap = new HashMap<>();
//         defaultMap.put("my.default.prop", "defaultValue");
//         // Add the defaults to the DefaultValuesConfigSource obtained from the config
//         DefaultValuesConfigSource defaults = config.getDefaultValues();
//         defaults.addDefaults(defaultMap);
//         // The config should now resolve the property from the default values source
//         String value = config.getValue("my.default.prop", String.class);
//         assertEquals("defaultValue", value, "The value should be read from the default values source");
//         // Also verify the ConfigValue API returns the same result
//         ConfigValue configValue = config.getConfigValue("my.default.prop");
//         assertNotNull(configValue, "ConfigValue should not be null for a default property");
//         assertEquals("defaultValue", configValue.getValue(), "ConfigValue should contain the default value");
//     }

//     @Test
//     void getDefaultValues_defaultValuesPresent() {
//         // Builder with explicit default values
//         Map<String, String> defaultsMap = new HashMap<>();
//         defaultsMap.put("app.name", "demo");
//         defaultsMap.put("app.port", "8080");
//         builder.withDefaultValues(defaultsMap);
//         SmallRyeConfig cfg = builder.build();
//         // Verify the DefaultValuesConfigSource is non‑null
//         DefaultValuesConfigSource source = cfg.getDefaultValues();
//         assertNotNull(source, "DefaultValuesConfigSource must not be null");
//         // Verify each entry can be resolved via the config API
//         defaultsMap.forEach((k, v) -> {
//             String resolved = cfg.getValue(k, String.class);
//             assertEquals(v, resolved, "Default value for key '" + k + "' should be returned");
//         });
//     }

//     @Test
//     void getDefaultValues_emptyDefaultValues() {
//         // Builder with an explicit empty map
//         builder.withDefaultValues(Collections.emptyMap());
//         SmallRyeConfig cfg = builder.build();
//         DefaultValuesConfigSource source = cfg.getDefaultValues();
//         assertNotNull(source, "DefaultValuesConfigSource must not be null");
//         // The source should contain no entries – trying to resolve any key returns null
//         ConfigValue cv = cfg.getConfigValue("any.key");
//         assertNull(cv, "No default value should be present for any key");
//     }

//     @Test
//     void getDefaultValues_nullDefaultValuesHandling() {
//         // Subclass the builder to force getDefaultValues() to return null
//         SmallRyeConfigBuilder nullBuilder = new SmallRyeConfigBuilder() {
// 
//             @Override
//             public Map<String, String> getDefaultValues() {
//                 // simulate a null map from the builder
//                 return null;
//             }
//         };
//         SmallRyeConfig cfg = nullBuilder.build();
//         DefaultValuesConfigSource source = cfg.getDefaultValues();
//         assertNotNull(source, "Even when builder returns null, a DefaultValuesConfigSource must be created");
//         // No values should be present
//         ConfigValue cv = cfg.getConfigValue("any.key");
//         assertNull(cv, "No default values should be present when builder supplies null");
//     }

//     @Test
//     void getDefaultValues_multipleCallsConsistency() {
//         DefaultValuesConfigSource first = config.getDefaultValues();
//         DefaultValuesConfigSource second = config.getDefaultValues();
//         assertSame(first, second, "Multiple calls must return the same DefaultValuesConfigSource instance");
//     }

//     @Test
//     void getDefaultValues_defensiveCopyOfBuilderMap() {
//         Map<String, String> mutableMap = new HashMap<>();
//         mutableMap.put("key1", "value1");
//         mutableMap.put("key2", "value2");
//         builder.withDefaultValues(mutableMap);
//         SmallRyeConfig cfg = builder.build();
//         // Mutate the original map after the config has been built
//         mutableMap.put("key1", "newValue");
//         mutableMap.remove("key2");
//         mutableMap.put("key3", "value3");
//         // The config must still expose the snapshot taken at construction time
//         assertEquals("value1", cfg.getValue("key1", String.class), "Snapshot must retain original value for key1");
//         assertEquals("value2", cfg.getValue("key2", String.class), "Snapshot must retain original value for key2");
//         assertNull(cfg.getValue("key3", String.class), "Key added after construction must not be visible");
//     }

//     @Test
//     void getDefaultValues_specialCharactersInKeysAndValues() {
//         Map<String, String> specials = new HashMap<>();
//         specials.put("app.name", "My Application");
//         specials.put("app[0]", "first");
//         specials.put("app space", "contains space");
//         specials.put("app.µñïçødë", "unicode‑value");
//         specials.put("complex.key[1].sub", "nested[brackets]");
//         builder.withDefaultValues(specials);
//         SmallRyeConfig cfg = builder.build();
//         specials.forEach((k, v) -> {
//             String resolved = cfg.getValue(k, String.class);
//             assertEquals(v, resolved, "Special key/value pair must be preserved unchanged");
//         });
//     }

//     @Test
//     void getDefaultValues_duplicateKeyHandling() {
//         Map<String, String> dupMap = new HashMap<>();
//         dupMap.put("dup.key", "first");
//         // second overwrites first per Map contract
//         dupMap.put("dup.key", "second");
//         builder.withDefaultValues(dupMap);
//         SmallRyeConfig cfg = builder.build();
//         String resolved = cfg.getValue("dup.key", String.class);
//         assertEquals("second", resolved, "The last value associated with a duplicate key must win");
//     }

//     @Test
//     void getDefaultValues_consistencyAfterOtherApiCalls() {
//         // Prepare defaults
//         Map<String, String> defaults = new HashMap<>();
//         defaults.put("some.prop", "someValue");
//         builder.withDefaultValues(defaults);
//         SmallRyeConfig cfg = builder.build();
//         // Trigger other API calls
//         String dummy = cfg.getValue("some.prop", String.class);
//         assertEquals("someValue", dummy, "Sanity check before further calls");
//         // Verify identity after other calls
//         DefaultValuesConfigSource first = cfg.getDefaultValues();
//         DefaultValuesConfigSource second = cfg.getDefaultValues();
//         assertSame(first, second, "Identity must be preserved after other config operations");
//     }

//     @Test
//     void getDefaultValues_unmodifiableBuilderMap() {
//         Map<String, String> original = new HashMap<>();
//         original.put("immutable.key", "immutableValue");
//         Map<String, String> unmodifiable = Collections.unmodifiableMap(original);
//         // The builder should accept an unmodifiable map without throwing
//         builder.withDefaultValues(unmodifiable);
//         SmallRyeConfig cfg = builder.build();
//         DefaultValuesConfigSource source = cfg.getDefaultValues();
//         assertNotNull(source, "Source must be created even when builder map is unmodifiable");
//         // Verify the value is still accessible
//         assertEquals("immutableValue", cfg.getValue("immutable.key", String.class));
//     }

//     @Test
//     void getDefaultValues_ordinalOfDefaultValuesSource() {
//         DefaultValuesConfigSource source = config.getDefaultValues();
//         int ordinal = source.getOrdinal();
//         // ConfigSource.DEFAULT_ORDINAL is defined in the MicroProfile Config API (value 100)
//         assertEquals(ConfigSource.DEFAULT_ORDINAL, ordinal, "DefaultValuesConfigSource should report the default ordinal");
//     }

    @Override
    public Map<String, String> getProperties() {
        // Return an unmodifiable view to protect the internal map.
        return Collections.unmodifiableMap(properties);
    }

    @Override
    public String getValue(String propertyName) {
        return properties.get(propertyName);
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public int getOrdinal() {
        // Must match the MicroProfile default ordinal (100).
        return ConfigSource.DEFAULT_ORDINAL;
    }
}