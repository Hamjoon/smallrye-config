package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.util.*;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentMatchers;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getConfigSources_Test {

    /**
     * Builder that allows us to inject discovered/default sources & interceptors.
     */
    private static class TestBuilder extends SmallRyeConfigBuilder {

        private List<ConfigSource> discoveredSources = Collections.emptyList();

        private List<ConfigSource> defaultSources = Collections.emptyList();

        private List<InterceptorWithPriority> discoveredInterceptors = Collections.emptyList();

        private List<InterceptorWithPriority> defaultInterceptors = Collections.emptyList();

        TestBuilder withDiscoveredSources(List<ConfigSource> src) {
            this.discoveredSources = src;
            return this;
        }

        TestBuilder withDefaultSources(List<ConfigSource> src) {
            this.defaultSources = src;
            return this;
        }

//         TestBuilder withDiscoveredInterceptors(List<ConfigSourceInterceptor> ints) {
//             List<InterceptorWithPriority> list = new ArrayList<>();
//             for (ConfigSourceInterceptor i : ints) {
//                 // InterceptorWithPriority has a constructor (ConfigSourceInterceptor, int)
//                 list.add(new InterceptorWithPriority(i, i.getPriority()));
//             }
//             this.discoveredInterceptors = list;
//             return this;
//         }

//         TestBuilder withDefaultInterceptors(List<ConfigSourceInterceptor> ints) {
//             List<InterceptorWithPriority> list = new ArrayList<>();
//             for (ConfigSourceInterceptor i : ints) {
//                 list.add(new InterceptorWithPriority(i, i.getPriority()));
//             }
//             this.defaultInterceptors = list;
//             return this;
//         }

        @Override
        protected List<ConfigSource> discoverSources() {
            return discoveredSources;
        }

        @Override
        protected List<ConfigSource> getDefaultSources() {
            return defaultSources;
        }

        @Override
        protected List<InterceptorWithPriority> discoverInterceptors() {
            return discoveredInterceptors;
        }

        @Override
        protected List<InterceptorWithPriority> getDefaultInterceptors() {
            return defaultInterceptors;
        }
    }

    /**
     * Simple {@link ConfigSource} implementation used in many tests.
     */
    private static class SimpleConfigSource implements ConfigSource {

        private final String name;

        private final int ordinal;

        private final Map<String, String> props;

        SimpleConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = props;
        }

        @Override
        public Map<String, String> getProperties() {
            return props;
        }

        @Override
        public String getValue(String key) {
            return props.get(key);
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
    }

    /* --------------------------------------------------------------------- */
    private static class TestLogHandler extends Handler {

        private final List<LogRecord> records = new ArrayList<>();

        @Override
        public void publish(LogRecord record) {
            records.add(record);
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() throws SecurityException {
        }

        List<LogRecord> getRecords() {
            return records;
        }
    }

    /**
     * Helper that materialises an {@link Iterable} into a {@link List}.
     */
    private static <T> List<T> toList(Iterable<T> iterable) {
        List<T> list = new ArrayList<>();
        for (T t : iterable) {
            list.add(t);
        }
        return list;
    }

    /**
     * Retrieves the internal {@link SmallRyeConfig.ConfigSources} via reflection.
     */
    private static Object getConfigSourcesInternal(SmallRyeConfig config) throws Exception {
        var field = SmallRyeConfig.class.getDeclaredField("configSources");
        field.setAccessible(true);
        return field.get(config);
    }

    /**
     * Retrieves the {@link SmallRyeConfig.ConfigSources.PropertyNames} via reflection.
     */
    private static Object getPropertyNamesInternal(SmallRyeConfig config) throws Exception {
        var cfgSrcs = getConfigSourcesInternal(config);
        var method = cfgSrcs.getClass().getDeclaredMethod("getPropertyNames");
        method.setAccessible(true);
        return method.invoke(cfgSrcs);
    }

    /**
     * Helper that creates a tiny {@link ConfigSource} containing a single property.
     */
    private static ConfigSource config(String key, String value) {
        return new SimpleConfigSource("KeyValuesConfigSource", 100, Map.of(key, value));
    }

    /**
     * Verify that a user supplied {@link ConfigSource} is present in the
     * iterable returned by {@code getConfigSources()}.
     */
    @Test
    void shouldContainUserProvidedSource() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "1234")).build();
        List<ConfigSource> sources = toList(config.getConfigSources());
        boolean found = sources.stream().anyMatch(cs -> cs.getName().equals("KeyValuesConfigSource"));
        assertTrue(found, "Custom KeyValuesConfigSource should be present");
    }

    /**
     * Verify that sources are ordered by descending ordinal (higher ordinal first).
     * The {@link EnvConfigSource} used here has an ordinal of 300, whereas the
     * {@code KeyValuesConfigSource} has the default ordinal of 100.
     */
    @Test
    void shouldOrderSourcesByOrdinalDescending() {
        ConfigSource envSource = new EnvConfigSource(Map.of("ENV_VAR", "value"), 300);
        ConfigSource kvSource = config("my.prop", "1234");
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(envSource, kvSource).build();
        List<ConfigSource> sources = toList(config.getConfigSources());
        assertEquals(envSource.getName(), sources.get(0).getName(), "Source with highest ordinal should appear first");
        assertEquals(kvSource.getName(), sources.get(1).getName(), "Source with lower ordinal should appear after the higher one");
    }

    /**
     * Verify that the internal {@code DefaultValuesConfigSource} is always added.
     * Its name is {@code DefaultValuesConfigSource}.
     */
    @Test
    void shouldContainDefaultValuesSource() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "1234")).build();
        List<ConfigSource> sources = toList(config.getConfigSources());
        boolean found = sources.stream().anyMatch(cs -> cs.getName().equals("DefaultValuesConfigSource"));
        assertTrue(found, "DefaultValuesConfigSource should be present in the list of sources");
    }

    @Test
    void shouldContainOnlyDefaultValuesWhenNoSourcesDefined() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        List<ConfigSource> sources = toList(config.getConfigSources());
        assertEquals(1, sources.size(), "Only the automatically added DefaultValuesConfigSource must be present");
        assertEquals("DefaultValuesConfigSource", sources.get(0).getName(), "The sole source must be the DefaultValuesConfigSource");
    }

    @Test
    void shouldOrderExplicitSourcesByOrdinalAndAppendDefaultValues() {
        ConfigSource high = new SimpleConfigSource("explicit-high", 200, Map.of("a", "1"));
        ConfigSource low = new SimpleConfigSource("explicit-low", 100, Map.of("b", "2"));
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(high, low).build();
        List<ConfigSource> sources = toList(config.getConfigSources());
        assertEquals(3, sources.size(), "Two explicit sources + default values");
        assertEquals("explicit-high", sources.get(0).getName());
        assertEquals("explicit-low", sources.get(1).getName());
        assertEquals("DefaultValuesConfigSource", sources.get(2).getName());
    }

    @Test
    void shouldPreserveStableOrderWhenOrdinalsAreEqual() {
        ConfigSource first = new SimpleConfigSource("src-first", 150, Map.of("x", "1"));
        ConfigSource second = new SimpleConfigSource("src-second", 150, Map.of("y", "2"));
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(first, second).build();
        List<ConfigSource> sources = toList(config.getConfigSources());
        assertEquals(3, sources.size());
        assertEquals("src-first", sources.get(0).getName(), "Insertion order must be kept for equal ordinals");
        assertEquals("src-second", sources.get(1).getName());
    }

//     @Test
//     void shouldIncludeDiscoveredSourcesBeforeExplicitOnes() {
//         ConfigSource discovered = new SimpleConfigSource("discovered", 300, Map.of("d", "val"));
//         ConfigSource explicit = new SimpleConfigSource("explicit", 200, Map.of("e", "val"));
//         SmallRyeConfig config = new TestBuilder().withDiscoveredSources(List.of(discovered)).withSources(explicit).addDiscoveredSources().addDefaultSources(false).build();
//         List<ConfigSource> sources = toList(config.getConfigSources());
//         // order: discovered (300) -> explicit (200) -> default values
//         assertEquals(3, sources.size());
//         assertEquals("discovered", sources.get(0).getName());
//         assertEquals("explicit", sources.get(1).getName());
//         assertEquals("DefaultValuesConfigSource", sources.get(2).getName());
//     }

    @Test
    void shouldAddDefaultSourcesBeforeExplicitAndDiscovered() {
        ConfigSource defaultSrc = new SimpleConfigSource("default-src", 400, Map.of("def", "v"));
        ConfigSource explicit = new SimpleConfigSource("explicit", 200, Map.of("e", "v"));
        ConfigSource discovered = new SimpleConfigSource("discovered", 300, Map.of("d", "v"));
        SmallRyeConfig config = new TestBuilder().withDefaultSources(List.of(defaultSrc)).withDiscoveredSources(List.of(discovered)).withSources(explicit).addDefaultSources().addDiscoveredSources().build();
        List<ConfigSource> sources = toList(config.getConfigSources());
        // order: default (400) -> discovered (300) -> explicit (200) -> default values
        assertEquals(4, sources.size());
        assertEquals("default-src", sources.get(0).getName());
        assertEquals("discovered", sources.get(1).getName());
        assertEquals("explicit", sources.get(2).getName());
        assertEquals("DefaultValuesConfigSource", sources.get(3).getName());
    }

//     @Test
//     void shouldIgnoreInterceptorsWhenReturningConfigSources() {
//         ConfigSourceInterceptor interceptor = mock(ConfigSourceInterceptor.class);
//         when(interceptor.getPriority()).thenReturn(0);
//         ConfigSource src = new SimpleConfigSource("src", 200, Map.of("k", "v"));
//         SmallRyeConfig config = new TestBuilder().withDiscoveredInterceptors(List.of(interceptor)).withSources(src).addDiscoveredInterceptors().addDefaultSources(false).addDiscoveredSources(false).build();
//         List<ConfigSource> sources = toList(config.getConfigSources());
//         // only the explicit source + default values must be present
//         assertEquals(2, sources.size());
//         assertEquals("src", sources.get(0).getName());
//         assertEquals("DefaultValuesConfigSource", sources.get(1).getName());
//     }

//     @Test
//     void shouldPlaceProfileSourcesBeforeExplicitAndDefaultValues() {
//         ProfileConfigSourceFactory profileFactory = mock(ProfileConfigSourceFactory.class);
//         ConfigSource profileA = new SimpleConfigSource("profile-a", 250, Map.of("pa", "1"));
//         ConfigSource profileB = new SimpleConfigSource("profile-b", 150, Map.of("pb", "2"));
//         when(profileFactory.getProfiles()).thenReturn(new String[] { "test" });
//         when(profileFactory.getConfigSources(ArgumentMatchers.any())).thenReturn(List.of(profileA, profileB));
//         ConfigurableConfigSource profileConfigurable = mock(ConfigurableConfigSource.class);
//         when(profileConfigurable.getFactory()).thenReturn(profileFactory);
//         when(profileConfigurable.getOrdinal()).thenReturn(0);
//         ConfigSource explicit = new SimpleConfigSource("explicit", 200, Map.of("e", "v"));
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(explicit).withConfigSources(profileConfigurable).addDefaultSources(false).addDiscoveredSources(false).build();
//         List<ConfigSource> sources = toList(config.getConfigSources());
//         // Expected order after sorting: profile-a (250), explicit (200), profile-b (150), DefaultValuesConfigSource
//         assertEquals(4, sources.size());
//         assertEquals("profile-a", sources.get(0).getName());
//         assertEquals("explicit", sources.get(1).getName());
//         assertEquals("profile-b", sources.get(2).getName());
//         assertEquals("DefaultValuesConfigSource", sources.get(3).getName());
//     }

//     @Test
//     void shouldLogWarningWhenLocationSourcesAreMissing() {
//         Logger logger = Logger.getLogger(ConfigLogging.class.getName());
//         TestLogHandler handler = new TestLogHandler();
//         logger.addHandler(handler);
//         logger.setLevel(Level.WARNING);
//         AbstractLocationConfigSourceFactory locFactory = mock(AbstractLocationConfigSourceFactory.class);
//         when(locFactory.getConfigSources(ArgumentMatchers.any())).thenReturn(Collections.emptyList());
//         ConfigurableConfigSource locConfigurable = mock(ConfigurableConfigSource.class);
//         when(locConfigurable.getFactory()).thenReturn(locFactory);
//         when(locConfigurable.getOrdinal()).thenReturn(0);
//         SmallRyeConfig config = new TestBuilder().withDiscoveredSources(Collections.emptyList()).withSources(locConfigurable).addDiscoveredSources().addDefaultSources(false).build();
//         // Force evaluation of config sources (which triggers the warning)
//         toList(config.getConfigSources());
//         boolean warned = handler.getRecords().stream().anyMatch(r -> r.getLevel() == Level.WARNING && r.getMessage().contains("configLocationsNotFound"));
//         assertTrue(warned, "A warning about missing config locations should have been logged");
//         logger.removeHandler(handler);
//     }

//     @Test
//     void shouldIncludeLateConfigurableSourcesAfterProfiles() {
//         ProfileConfigSourceFactory profileFactory = mock(ProfileConfigSourceFactory.class);
//         ConfigSource profile = new SimpleConfigSource("profile-src", 250, Map.of("p", "v"));
//         when(profileFactory.getProfiles()).thenReturn(new String[] { "test" });
//         when(profileFactory.getConfigSources(ArgumentMatchers.any())).thenReturn(List.of(profile));
//         ConfigurableConfigSource profileConfigurable = mock(ConfigurableConfigSource.class);
//         when(profileConfigurable.getFactory()).thenReturn(profileFactory);
//         when(profileConfigurable.getOrdinal()).thenReturn(0);
//         ConfigurableConfigSource lateConfigurable = mock(ConfigurableConfigSource.class);
//         ConfigSource late = new SimpleConfigSource("late-src", 180, Map.of("l", "v"));
//         when(lateConfigurable.getFactory()).thenReturn(mock(ConfigSourceFactory.class));
//         when(lateConfigurable.getConfigSources(ArgumentMatchers.any())).thenReturn(List.of(late));
//         when(lateConfigurable.getOrdinal()).thenReturn(0);
//         ConfigSource explicit = new SimpleConfigSource("explicit", 200, Map.of("e", "v"));
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(explicit).withConfigSources(profileConfigurable, lateConfigurable).addDefaultSources(false).addDiscoveredSources(false).build();
//         List<ConfigSource> sources = toList(config.getConfigSources());
//         // Expected order after sorting: profile (250), explicit (200), late (180), DefaultValuesConfigSource
//         assertEquals(4, sources.size());
//         assertEquals("profile-src", sources.get(0).getName());
//         assertEquals("explicit", sources.get(1).getName());
//         assertEquals("late-src", sources.get(2).getName());
//         assertEquals("DefaultValuesConfigSource", sources.get(3).getName());
//     }

    @Test
    void propertyNamesCacheIsEmptyUntilRequested() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // Call getConfigSources() – should not touch PropertyNames cache
        toList(config.getConfigSources());
        // Access the internal PropertyNames via reflection
        Object propertyNames = getPropertyNamesInternal(config);
        var namesField = propertyNames.getClass().getDeclaredField("names");
        namesField.setAccessible(true);
        Set<?> namesSet = (Set<?>) namesField.get(propertyNames);
        assertTrue(namesSet.isEmpty(), "Names set must be empty before getPropertyNames() is called");
    }

    @Test
    void returnedIterableShouldBeUnmodifiable() {
        ConfigSource src = new SimpleConfigSource("immutable-src", 100, Map.of("k", "v"));
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(src).build();
        Iterable<ConfigSource> iterable = config.getConfigSources();
        assertThrows(UnsupportedOperationException.class, () -> {
            // The iterable is actually an unmodifiable List; casting to List enables add()
            ((List<ConfigSource>) iterable).add(src);
        });
    }

    @Test
    void successiveCallsReturnSameImmutableInstance() {
        ConfigSource src = new SimpleConfigSource("repeat-src", 200, Map.of("k", "v"));
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(src).build();
        Iterable<ConfigSource> first = config.getConfigSources();
        Iterable<ConfigSource> second = config.getConfigSources();
        assertSame(first, second, "Repeated calls must return the same immutable Iterable instance");
    }

//     @Test
//     void configurableSourceReturningNoConfigSourceContributesNothing() {
//         ConfigurableConfigSource emptyConfigurable = mock(ConfigurableConfigSource.class);
//         when(emptyConfigurable.getFactory()).thenReturn(mock(ConfigSourceFactory.class));
//         when(emptyConfigurable.getConfigSources(ArgumentMatchers.any())).thenReturn(Collections.emptyList());
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withConfigSources(emptyConfigurable).addDefaultSources(false).addDiscoveredSources(false).build();
//         List<ConfigSource> sources = toList(config.getConfigSources());
//         assertEquals(1, sources.size(), "Only DefaultValuesConfigSource should be present");
//         assertEquals("DefaultValuesConfigSource", sources.get(0).getName());
//     }

    @Test
    void serializationRoundTripPreservesSourceList() throws Exception {
        ConfigSource src = new SimpleConfigSource("serial-src", 350, Map.of("k", "v"));
        SmallRyeConfig original = new SmallRyeConfigBuilder().withSources(src).build();
        // Serialize
        byte[] bytes;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(original);
            out.flush();
            bytes = bos.toByteArray();
        }
        // Deserialize
        SmallRyeConfig deserialized;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            deserialized = (SmallRyeConfig) in.readObject();
        }
        List<ConfigSource> sources = toList(deserialized.getConfigSources());
        assertEquals(2, sources.size());
        assertEquals("serial-src", sources.get(0).getName());
        assertEquals("DefaultValuesConfigSource", sources.get(1).getName());
    }

    @Test
    void negativeOrdinalSourceAppearsBeforeDefaultValues() {
        ConfigSource negative = new SimpleConfigSource("negative-src", -10, Map.of("n", "v"));
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(negative).build();
        List<ConfigSource> sources = toList(config.getConfigSources());
        assertEquals(2, sources.size());
        assertEquals("negative-src", sources.get(0).getName(), "Negative ordinal source must appear before the default‑values source");
        assertEquals("DefaultValuesConfigSource", sources.get(1).getName());
    }

    @Test
    void maximumOrdinalSourcePrecedesAllOthers() {
        ConfigSource max = new SimpleConfigSource("max-src", Integer.MAX_VALUE, Map.of("m", "v"));
        ConfigSource discovered = new SimpleConfigSource("discovered-mid", 1000, Map.of("d", "v"));
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(max, discovered).build();
        List<ConfigSource> sources = toList(config.getConfigSources());
        // Expected order: max (MAX_VALUE) -> discovered-mid (1000) -> default values
        assertEquals(3, sources.size());
        assertEquals("max-src", sources.get(0).getName());
        assertEquals("discovered-mid", sources.get(1).getName());
        assertEquals("DefaultValuesConfigSource", sources.get(2).getName());
    }
}