package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.io.*;
import java.lang.reflect.Field;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class SmallRyeConfig_getDefaultValues_Test {

    /**
     * Returns a simple {@link ConfigSource} implementation with the given name,
     * ordinal and a single property.
     */
    private static ConfigSource simpleConfigSource(String name, int ordinal, Map<String, String> props) {
        return new ConfigSource() {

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
                return name;
            }

            @Override
            public int getOrdinal() {
                return ordinal;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };
    }

    /**
     * The {@code getDefaultValues()} method must always return a non‑null {@link ConfigSource}
     * (the internal {@code DefaultValuesConfigSource}).
     */
    @Test
    void getDefaultValuesIsNeverNull() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        ConfigSource defaultSource = config.getDefaultValues();
        assertNotNull(defaultSource, "The default values ConfigSource must not be null");
    }

    /**
     * When the builder is supplied with explicit default values, those values must be
     * visible through the {@link ConfigSource} returned by {@code getDefaultValues()}.
     */
    @Test
    void defaultValuesProvidedAreReturnedByConfigSource() {
        Map<String, String> defaults = Map.of("my.default.prop", "defaultValue", "another.prop", "42");
        SmallRyeConfig config = new SmallRyeConfigBuilder().withDefaultValues(defaults).build();
        ConfigSource defaultSource = config.getDefaultValues();
        assertNotNull(defaultSource, "Default values source should be present");
        // Verify that each supplied default can be read back from the source
        defaults.forEach((key, expected) -> {
            String actual = defaultSource.getValue(key);
            assertEquals(expected, actual, "Default value for key '" + key + "' does not match");
        });
    }

    /**
     * If no default values are supplied, the source still exists but returns {@code null}
     * for any key that is not defined elsewhere.
     */
    @Test
    void defaultValuesSourceIsEmptyWhenNoDefaultsProvided() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        ConfigSource defaultSource = config.getDefaultValues();
        assertNotNull(defaultSource, "Default values source should always be present");
        // The source should not contain any of our test keys
        assertNull(defaultSource.getValue("non.existent.key"), "When no defaults are configured the source must return null for unknown keys");
    }

    @Test
    void defaultValuesRetrievalEmptyMap() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withDefaultValues(Collections.emptyMap()).build();
        ConfigSource source = config.getDefaultValues();
        assertNotNull(source, "DefaultValuesConfigSource must be present");
        assertNull(source.getValue("any.key"), "Empty default source must return null for any key");
    }

    @Test
    void defaultValuesRetrievalWithEntries() {
        Map<String, String> defaults = Map.of("app.name", "demo", "app.port", "8080");
        SmallRyeConfig config = new SmallRyeConfigBuilder().withDefaultValues(defaults).build();
        ConfigSource source = config.getDefaultValues();
        assertNotNull(source, "DefaultValuesConfigSource must be present");
        defaults.forEach((k, v) -> assertEquals(v, source.getValue(k), "DefaultValuesConfigSource should expose entry " + k));
    }

    @Test
    void defaultValuesIdentitySemantics() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        ConfigSource first = config.getDefaultValues();
        ConfigSource second = config.getDefaultValues();
        assertSame(first, second, "Multiple calls must return the identical ConfigSource instance");
    }

    @Test
    void nullMapIsTreatedAsEmpty() {
        // The builder API treats a null map as an empty one.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withDefaultValues(null).build();
        ConfigSource source = config.getDefaultValues();
        assertNotNull(source, "Even with a null map the default source must not be null");
        assertNull(source.getValue("any.key"), "Source should behave as empty");
    }

    @Test
    void defaultValuesAreCopiedFromSuppliedMap() {
        Map<String, String> mutable = new HashMap<>();
        mutable.put("key1", "value1");
        mutable.put("key2", "value2");
        SmallRyeConfig config = new SmallRyeConfigBuilder().withDefaultValues(mutable).build();
        // Mutate the original map after the config has been built
        mutable.put("key3", "value3");
        ConfigSource source = config.getDefaultValues();
        assertNull(source.getValue("key3"), "DefaultValuesConfigSource must not reflect later changes to the original map");
        assertEquals("value1", source.getValue("key1"));
        assertEquals("value2", source.getValue("key2"));
    }

    @Test
    void defaultValuesConfigSourceIsImmutable() throws Exception {
        Map<String, String> defaults = Map.of("immutable.key", "immutableValue");
        SmallRyeConfig config = new SmallRyeConfigBuilder().withDefaultValues(defaults).build();
        ConfigSource source = config.getDefaultValues();
        // Try to locate the internal map via reflection (the implementation uses a private final Map)
        Field mapField = source.getClass().getDeclaredField("properties");
        mapField.setAccessible(true);
        Object internalMap = mapField.get(source);
        assertTrue(internalMap instanceof Map, "Internal field should be a Map");
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) internalMap;
        // Attempt a modification – the map should be unmodifiable and throw
        assertThrows(UnsupportedOperationException.class, () -> map.put("newKey", "newValue"), "The internal map of DefaultValuesConfigSource must be immutable");
    }

    @Test
    void defaultsActAsFallbackWhenHigherOrdinalSourceExists() {
        Map<String, String> defaults = Map.of("app.name", "defaultApp", "app.port", "1234");
        // Custom source with higher ordinal (200) that overrides app.name
        ConfigSource custom = new ConfigSource() {

            private final Map<String, String> data = Map.of("app.name", "realApp");

            @Override
            public Map<String, String> getProperties() {
                return data;
            }

            @Override
            public String getValue(String propertyName) {
                return data.get(propertyName);
            }

            @Override
            public String getName() {
                return "customSource";
            }

            @Override
            public int getOrdinal() {
                return 200;
            }

            @Override
            public Set<String> getPropertyNames() {
                return data.keySet();
            }
        };
        // Use withSources() to add the custom source (addConfigSource() is not available in this version)
        SmallRyeConfig config = new SmallRyeConfigBuilder().withDefaultValues(defaults).withSources(custom).build();
        // Value from the higher‑ordinal source wins
        assertEquals("realApp", config.getValue("app.name", String.class));
        // Value only present in defaults is still resolved
        assertEquals("1234", config.getValue("app.port", String.class));
    }

    @Test
    void defaultValuesSourceHasLowOrdinal() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withDefaultValues(Map.of("feature.enabled", "false")).build();
        ConfigSource defaultSource = config.getDefaultValues();
        assertTrue(defaultSource.getOrdinal() < Integer.MAX_VALUE, "DefaultValuesConfigSource should have a low ordinal (lower than typical sources)");
    }

    @Test
    void serializationPreservesDefaultValues() throws Exception {
        Map<String, String> defaults = Map.of("svc.url", "http://localhost");
        SmallRyeConfig original = new SmallRyeConfigBuilder().withDefaultValues(defaults).build();
        // Serialize
        byte[] data;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(original);
            out.flush();
            data = bos.toByteArray();
        }
        // Deserialize
        SmallRyeConfig deserialized;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(data))) {
            deserialized = (SmallRyeConfig) in.readObject();
        }
        ConfigSource source = deserialized.getDefaultValues();
        assertNotNull(source, "DefaultValuesConfigSource must survive serialization");
        assertEquals("http://localhost", source.getValue("svc.url"));
    }

    @Test
    void deserializedConfigDoesNotThrowWhenAccessingDefaultValues() throws Exception {
        SmallRyeConfig original = new SmallRyeConfigBuilder().build();
        // Serialize / deserialize
        byte[] data;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(original);
            out.flush();
            data = bos.toByteArray();
        }
        SmallRyeConfig deserialized;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(data))) {
            deserialized = (SmallRyeConfig) in.readObject();
        }
        // Should not throw any exception
        assertDoesNotThrow(() -> deserialized.getDefaultValues(), "Calling getDefaultValues() on a deserialized config must not throw");
    }

    @Test
    void getDefaultValuesThrowsWhenConfigSourcesIsNull() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // Nullify the private field 'configSources' via reflection
        Field csField = SmallRyeConfig.class.getDeclaredField("configSources");
        csField.setAccessible(true);
        csField.set(config, null);
        Executable call = config::getDefaultValues;
        assertThrows(NullPointerException.class, call, "Calling getDefaultValues() with a null internal ConfigSources should throw NPE");
    }

    @Test
    void getDefaultValuesThrowsWhenDefaultValuesFieldIsNull() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // Obtain the inner ConfigSources instance
        Field csField = SmallRyeConfig.class.getDeclaredField("configSources");
        csField.setAccessible(true);
        Object configSources = csField.get(config);
        assertNotNull(configSources, "ConfigSources should be non‑null before tampering");
        // Nullify its 'defaultValues' field
        Field dvField = configSources.getClass().getDeclaredField("defaultValues");
        dvField.setAccessible(true);
        dvField.set(configSources, null);
        Executable call = config::getDefaultValues;
        assertThrows(NullPointerException.class, call, "Calling getDefaultValues() when the internal defaultValues field is null should throw NPE");
    }

    @Test
    void builderRejectsMapWithNullKey() {
        Map<String, String> badMap = new HashMap<>();
        badMap.put(null, "someValue");
        Executable build = () -> new SmallRyeConfigBuilder().withDefaultValues(badMap).build();
        assertThrows(IllegalArgumentException.class, build, "Builder must reject a map containing a null key");
    }

    @Test
    void builderRejectsMapWithNullValue() {
        Map<String, String> badMap = new HashMap<>();
        badMap.put("someKey", null);
        Executable build = () -> new SmallRyeConfigBuilder().withDefaultValues(badMap).build();
        assertThrows(IllegalArgumentException.class, build, "Builder must reject a map containing a null value");
    }

    @Disabled("Requires a custom SecurityManager that denies reflective access; not suitable for standard CI")
    @Test
    void securityManagerBlocksReflectiveTampering() {
        // This test is intentionally left as a placeholder to document the expected behaviour.
        // In an environment with a restrictive SecurityManager, attempts to set private fields via
        // reflection would raise AccessControlException.
    }
}
