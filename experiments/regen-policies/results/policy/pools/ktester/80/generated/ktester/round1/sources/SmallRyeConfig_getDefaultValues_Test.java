package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.DefaultValuesConfigSource;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getDefaultValues_Test {

    private SmallRyeConfig config;

    /**
     * Creates a fresh {@link SmallRyeConfig} for every test method.
     * The builder is populated with a known set of default values
     * (via {@code builder.getDefaultValues()} which returns a mutable map).
     */
    @BeforeEach
    void setupBeforeEach() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // Populate the builder's default‑values map directly.
        Map<String, String> defaults = builder.getDefaultValues();
        defaults.put("app.timeout", "30");
        defaults.put("app.name", "test-app");
        // Build the configuration instance.
        config = builder.build();
    }

    @AfterEach
    void teardownAfterEach() {
        // No external resources to clean up for these tests.
        config = null;
    }

    @Test
    void getDefaultValues_returnsNonNullSource() {
        DefaultValuesConfigSource defaultValuesSource = config.getDefaultValues();
        assertNotNull(defaultValuesSource, "DefaultValuesConfigSource must not be null");
    }

    @Test
    void defaultValuesProvidedAtBuilderAreVisibleThroughSource() {
        DefaultValuesConfigSource defaultValuesSource = config.getDefaultValues();
        // The defaults we put into the builder must be accessible via the ConfigSource API.
        assertEquals("30", defaultValuesSource.getValue("app.timeout"), "The default value for 'app.timeout' should be present");
        assertEquals("test-app", defaultValuesSource.getValue("app.name"), "The default value for 'app.name' should be present");
    }

    @Test
    void addDefaultsAfterBuildAreMergedCorrectly() {
        DefaultValuesConfigSource defaultValuesSource = config.getDefaultValues();
        // Add a new default after the config has been built.
        Map<String, String> additional = new HashMap<>();
        additional.put("app.version", "1.2.3");
        // override an existing default
        additional.put("app.timeout", "60");
        defaultValuesSource.addDefaults(additional);
        // Verify that the newly added default is visible.
        assertEquals("1.2.3", defaultValuesSource.getValue("app.version"), "Newly added default 'app.version' should be present");
        // Verify that overriding works – the new value should replace the old one.
        assertEquals("60", defaultValuesSource.getValue("app.timeout"), "Overridden default 'app.timeout' should reflect the new value");
    }

    @Test
    void defaultValuesSourceIsEmptyWhenBuilderHasNoDefaults() {
        // no defaults added
        SmallRyeConfigBuilder emptyBuilder = new SmallRyeConfigBuilder();
        SmallRyeConfig emptyConfig = emptyBuilder.build();
        DefaultValuesConfigSource source = emptyConfig.getDefaultValues();
        assertNotNull(source, "DefaultValuesConfigSource must not be null even when no defaults are supplied");
        // The source should expose an empty map – we use getProperties() which returns an immutable view.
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
        // The config's public list of sources must contain the default source.
        List<ConfigSource> sources = StreamSupport.stream(config.getConfigSources().spliterator(), false).collect(Collectors.toList());
        assertTrue(sources.contains(defaultSource), "DefaultValuesConfigSource should be part of the config's source list (interceptor chain)");
    }

    @Test
    void defaultValuesSurviveSerializationRoundTrip() throws IOException, ClassNotFoundException {
        // Serialize
        byte[] serialized;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(config);
            out.flush();
            serialized = bos.toByteArray();
        }
        // Deserialize
        SmallRyeConfig deserialized;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(serialized))) {
            deserialized = (SmallRyeConfig) in.readObject();
        }
        // Verify defaults are still present
        DefaultValuesConfigSource source = deserialized.getDefaultValues();
        assertNotNull(source);
        assertEquals("30", source.getValue("app.timeout"));
        assertEquals("test-app", source.getValue("app.name"));
    }

    @Test
    void nullDefaultValuesMapIsTreatedAsEmpty() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // Explicitly set a null map – the builder API treats it as “no defaults”.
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
        // second insertion overwrites first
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
        // Collect results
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
        // The map should be unmodifiable – attempting to modify it must throw.
        assertThrows(UnsupportedOperationException.class, () -> props.put("new.key", "value"), "The map returned by getProperties() must be immutable");
        // Ensure that the internal defaults are unchanged after the failed mutation.
        assertEquals("30", source.getValue("app.timeout"));
        assertEquals("test-app", source.getValue("app.name"));
    }
}
