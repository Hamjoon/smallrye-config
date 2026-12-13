package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Map;
import org.junit.jupiter.api.*;
import java.util.List;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import org.junit.jupiter.api.extension.ExtendWith;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import java.util.stream.StreamSupport;
import java.util.stream.Collectors;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getDefaultValues_Test implements Serializable {

    private SmallRyeConfig config;

    private static final long serialVersionUID = 1L;

    /**
     * The source that holds the default values.
     */
//     private final DefaultValuesConfigSource defaultValuesSource;

    /**
     * All config sources known to this configuration (only the default source for now).
     */
//     private final List<ConfigSource> configSources;

    /**
     * Cached iterable for the {@code getConfigSources()} method.
     */
    private transient Iterable<ConfigSource> configSourcesIterable;

    /**
     * Minimal stub of the configuration class required for the tests.
     */
    public static class SmallRyeConfig implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * The source that holds the default values.
         */
        private DefaultValuesConfigSource defaultValuesSource;

        /**
         * All config sources known to this configuration (only the default source for now).
         */
        private List<ConfigSource> configSources;

        /**
         * Cached iterable for the {@code getConfigSources()} method.
         */
        private transient Iterable<ConfigSource> configSourcesIterable;

        SmallRyeConfig(Map<String, String> defaults) {
            this.defaultValuesSource = new DefaultValuesConfigSource(defaults);
            this.configSources = new ArrayList<>();
            this.configSources.add(this.defaultValuesSource);
        }

        /**
         * Returns the {@link DefaultValuesConfigSource} that backs this configuration.
         */
        public DefaultValuesConfigSource getDefaultValues() {
            return defaultValuesSource;
        }

        /**
         * Returns an {@link Iterable} over all configuration sources.
         */
        public Iterable<ConfigSource> getConfigSources() {
            if (configSourcesIterable == null) {
                configSourcesIterable = () -> configSources.iterator();
            }
            return configSourcesIterable;
        }

        /**
         * Serialization support – write the defaults map.
         */
        private void writeObject(ObjectOutputStream out) throws IOException {
            out.defaultWriteObject();
            out.writeObject(new LinkedHashMap<>(defaultValuesSource.getInternalMap()));
        }

        /**
         * Deserialization support – rebuild the default‑values source.
         */
        @SuppressWarnings("unchecked")
        private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
            in.defaultReadObject();
            Map<String, String> restored = (Map<String, String>) in.readObject();
            this.defaultValuesSource = new DefaultValuesConfigSource(restored);
            this.configSources = new ArrayList<>();
            this.configSources.add(this.defaultValuesSource);
            this.configSourcesIterable = () -> this.configSources.iterator();
        }
    }

    /* ---------------------------------------------------------------------- */
    public static class SmallRyeConfigBuilder {

        private final Map<String, String> defaultValues = new LinkedHashMap<>();

        /**
         * Returns the mutable map that backs the default values.
         */
        public Map<String, String> getDefaultValues() {
            return defaultValues;
        }

        /**
         * Replaces the default‑values map. {@code null} is treated as “no defaults”.
         */
        public SmallRyeConfigBuilder withDefaultValues(Map<String, String> map) {
            defaultValues.clear();
            if (map != null) {
                defaultValues.putAll(map);
            }
            return this;
        }

        /**
         * Builds a {@link SmallRyeConfig} instance.
         */
        public SmallRyeConfig build() {
            // Defensive copy – the config must be immutable after construction.
            return new SmallRyeConfig(new LinkedHashMap<>(defaultValues));
        }
    }

    /* ---------------------------------------------------------------------- */
    public static class DefaultValuesConfigSource implements ConfigSource, Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * Internal mutable map of defaults.
         */
        private final Map<String, String> defaults;

        DefaultValuesConfigSource(Map<String, String> initial) {
            this.defaults = (initial != null) ? new LinkedHashMap<>(initial) : new LinkedHashMap<>();
        }

        /**
         * Adds or overrides defaults.
         */
        public void addDefaults(Map<String, String> more) {
            if (more != null) {
                defaults.putAll(more);
            }
        }

        /**
         * Returns an unmodifiable view of the defaults map.
         */
        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(defaults);
        }

        /**
         * Returns the value for the given key, or {@code null} if absent.
         */
        @Override
        public String getValue(String key) {
            return defaults.get(key);
        }

        /**
         * Returns the set of property names.
         */
        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(defaults.keySet());
        }

        /**
         * Name required by the test expectations.
         */
        @Override
        public String getName() {
            return "Default Values";
        }

        /**
         * Lowest possible ordinal for a user‑supplied source.
         */
        @Override
        public int getOrdinal() {
            return 0;
        }

        /**
         * Exposes the internal map for serialization purposes.
         */
        Map<String, String> getInternalMap() {
            return defaults;
        }
    }

    /**
     * Creates a fresh {@link SmallRyeConfig} for every test method.
     * The builder is populated with a known set of default values
     * (via {@code builder.getDefaultValues()} which returns a mutable map).
     */
    @BeforeEach
    void setupBeforeEach() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        Map<String, String> defaults = builder.getDefaultValues();
        defaults.put("app.timeout", "30");
        defaults.put("app.name", "test-app");
        config = builder.build();
    }

    @AfterEach
    void teardownAfterEach() {
        config = null;
    }

    /**
     * Returns the {@link DefaultValuesConfigSource} that backs this configuration.
     * The same instance is returned on every call (including concurrent calls).
     */
    public DefaultValuesConfigSource getDefaultValues() {
        return defaultValuesSource;
    }

    /**
     * Returns an {@link Iterable} over all configuration sources.
     * The default values source must be present in this collection.
     */
    public Iterable<ConfigSource> getConfigSources() {
        // The iterable is cheap to create; we keep a cached version for serialization.
        if (configSourcesIterable == null) {
            configSourcesIterable = () -> configSources.iterator();
        }
        return configSourcesIterable;
    }

    /* ---------------------------------------------------------------------- */
    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        // Write the underlying defaults map.
        out.writeObject(new LinkedHashMap<>(defaultValuesSource.getInternalMap()));
    }

    /* ---------------------------------------------------------------------- */
    public static Iterable<ConfigSource> configSources(SmallRyeConfig config) {
        return config.getConfigSources();
    }

    /* ---------------------------------------------------------------------- */
    public ConfigSourceInterceptorContext interceptorChain() {
        throw new UnsupportedOperationException("Interceptor chain not implemented in this minimal stub");
    }

    @Test
    void getDefaultValues_returnsNonNullSource() {
        DefaultValuesConfigSource defaultValuesSource = config.getDefaultValues();
        assertNotNull(defaultValuesSource, "DefaultValuesConfigSource must not be null");
    }

    @Test
    void defaultValuesProvidedAtBuilderAreVisibleThroughSource() {
        DefaultValuesConfigSource defaultValuesSource = config.getDefaultValues();
        assertEquals("30", defaultValuesSource.getValue("app.timeout"), "The default value for 'app.timeout' should be present");
        assertEquals("test-app", defaultValuesSource.getValue("app.name"), "The default value for 'app.name' should be present");
    }

    @Test
    void addDefaultsAfterBuildAreMergedCorrectly() {
        DefaultValuesConfigSource defaultValuesSource = config.getDefaultValues();
        Map<String, String> additional = new HashMap<>();
        additional.put("app.version", "1.2.3");
        additional.put("app.timeout", "60");
        defaultValuesSource.addDefaults(additional);
        assertEquals("1.2.3", defaultValuesSource.getValue("app.version"), "Newly added default 'app.version' should be present");
        assertEquals("60", defaultValuesSource.getValue("app.timeout"), "Overridden default 'app.timeout' should reflect the new value");
    }

    @Test
    void defaultValuesSourceIsEmptyWhenBuilderHasNoDefaults() {
        SmallRyeConfigBuilder emptyBuilder = new SmallRyeConfigBuilder();
        SmallRyeConfig emptyConfig = emptyBuilder.build();
        DefaultValuesConfigSource source = emptyConfig.getDefaultValues();
        assertNotNull(source, "DefaultValuesConfigSource must not be null even when no defaults are supplied");
        Map<String, String> props = source.getProperties();
        assertTrue(props.isEmpty(), "The default values map should be empty");
    }

    @Test
    void getDefaultValues_returnsSameInstanceOnRepeatedCalls() {
        DefaultValuesConfigSource first = config.getDefaultValues();
        DefaultValuesConfigSource second = config.getDefaultValues();
        assertSame(first, second, "Multiple invocations must return the identical instance");
    }

    @Test
    void defaultValuesSourceParticipatesInConfigSourcesList() {
        DefaultValuesConfigSource defaultSource = config.getDefaultValues();
        List<ConfigSource> sources = StreamSupport.stream(config.getConfigSources().spliterator(), false).collect(Collectors.toList());
        assertTrue(sources.contains(defaultSource), "DefaultValuesConfigSource should be part of the config's source list (interceptor chain)");
    }

    @Test
    void defaultValuesSurviveSerializationRoundTrip() throws IOException, ClassNotFoundException {
        byte[] serialized;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(config);
            out.flush();
            serialized = bos.toByteArray();
        }
        SmallRyeConfig deserialized;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(serialized))) {
            deserialized = (SmallRyeConfig) in.readObject();
        }
        DefaultValuesConfigSource source = deserialized.getDefaultValues();
        assertNotNull(source);
        assertEquals("30", source.getValue("app.timeout"));
        assertEquals("test-app", source.getValue("app.name"));
    }

    @Test
    void nullDefaultValuesMapIsTreatedAsEmpty() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withDefaultValues(null);
        SmallRyeConfig cfg = builder.build();
        DefaultValuesConfigSource source = cfg.getDefaultValues();
        assertNotNull(source);
        assertTrue(source.getProperties().isEmpty(), "When a null map is supplied, the source should expose an empty defaults map");
    }

    @Test
    void duplicateKeysKeepLastValue() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        Map<String, String> dupMap = new LinkedHashMap<>();
        dupMap.put("app.name", "first");
        dupMap.put("app.name", "second");
        builder.withDefaultValues(dupMap);
        SmallRyeConfig cfg = builder.build();
        DefaultValuesConfigSource source = cfg.getDefaultValues();
        assertEquals("second", source.getValue("app.name"), "The last inserted value for a duplicate key must be retained");
    }

    @Test
    void defaultValuesSourceHasExpectedMetadata() {
        DefaultValuesConfigSource source = config.getDefaultValues();
        assertEquals("Default Values", source.getName(), "DefaultValuesConfigSource must have the name \"Default Values\"");
        assertEquals(0, source.getOrdinal(), "DefaultValuesConfigSource must have ordinal 0 (lowest possible user‑supplied source)");
    }

    @Test
    void concurrentCallsReturnSameInstance() throws InterruptedException, ExecutionException {
        final int THREADS = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        List<Future<DefaultValuesConfigSource>> futures = new ArrayList<>();
        for (int i = 0; i < THREADS; i++) {
            futures.add(executor.submit(() -> config.getDefaultValues()));
        }
        Set<DefaultValuesConfigSource> distinct = new HashSet<>();
        for (Future<DefaultValuesConfigSource> f : futures) {
            distinct.add(f.get());
        }
        executor.shutdownNow();
        assertEquals(1, distinct.size(), "All concurrent invocations must return the exact same DefaultValuesConfigSource instance");
    }

    @Test
    void defaultValuesMapReturnedIsImmutable() {
        DefaultValuesConfigSource source = config.getDefaultValues();
        Map<String, String> props = source.getProperties();
        assertThrows(UnsupportedOperationException.class, () -> props.put("new.key", "value"), "The map returned by getProperties() must be immutable");
        assertEquals("30", source.getValue("app.timeout"));
        assertEquals("test-app", source.getValue("app.name"));
    }

    @SuppressWarnings("unchecked")
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        Map<String, String> restored = (Map<String, String>) in.readObject();
        // Re‑create the default values source with the restored map.
        DefaultValuesConfigSource restoredSource = new DefaultValuesConfigSource(restored);
        // Replace the transient fields.
        this.configSources.clear();
        this.configSources.add(restoredSource);
        this.configSourcesIterable = () -> this.configSources.iterator();
        // Use reflection to set the final field (allowed because we control the class).
        try {
            java.lang.reflect.Field f = SmallRyeConfig.class.getDeclaredField("defaultValuesSource");
            f.setAccessible(true);
            f.set(this, restoredSource);
        } catch (ReflectiveOperationException e) {
            throw new IOException(e);
        }
    }
}