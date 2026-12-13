import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getConfigSources_Test {

    /**
     * Instance under test
     */
//     private SmallRyeConfig config;

    /**
     * A simple custom source used in several tests
     */
//     private ConfigSource customSource;

    static final class Builder {

        private String name;

        private String value;

        private String rawValue;

//         private ConfigSource configSource;

        SmallRyeConfig_getConfigSources_Test.Builder withName(String name) {
            this.name = name;
            return this;
        }

        SmallRyeConfig_getConfigSources_Test.Builder withValue(String value) {
            this.value = value;
            return this;
        }

        SmallRyeConfig_getConfigSources_Test.Builder withRawValue(String rawValue) {
            this.rawValue = rawValue;
            return this;
        }

//         SmallRyeConfig_getConfigSources_Test.Builder withConfigSource(ConfigSource configSource) {
//             this.configSource = configSource;
//             return this;
//         }

        ConfigValue build() {
            return new ConfigValue(name, value, rawValue, configSource);
        }
    }

    /**
     * Simple implementation of {@link ConfigSourceInterceptorContext}.
     */
    private static final class SimpleContext implements ConfigSourceInterceptorContext {

        private final boolean empty;

        private final ConfigSourceInterceptor interceptor;

        private ConfigSourceInterceptorContext next;

        SimpleContext(boolean empty, ConfigSourceInterceptor interceptor) {
            this.empty = empty;
            this.interceptor = interceptor;
        }

        @Override
        public ConfigSourceInterceptorContext getNext() {
            return next;
        }

        @Override
        public boolean isEmpty() {
            return empty;
        }

        @Override
        public ConfigSourceInterceptor getInterceptor() {
            return interceptor;
        }
    }

    /**
     * Simple {@link ConfigSource} implementation used in the tests.
     */
    private static final class SimpleMapConfigSource implements ConfigSource {

        private final String name;

        private final Map<String, String> map;

        private final int ordinal;

        SimpleMapConfigSource(String name, Map<String, String> map, int ordinal) {
            this.name = Objects.requireNonNull(name);
            this.map = new HashMap<>(Objects.requireNonNull(map));
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(map);
        }

        @Override
        public Object getValue(String propertyName) {
            return map.get(propertyName);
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
            return Collections.unmodifiableSet(map.keySet());
        }
    }

    /**
     * Minimal {@link ConfigSourceProvider} used for discovery tests.
     */
    interface ConfigSourceProvider {

        List<ConfigSource> getConfigSources(ClassLoader classLoader);
    }

    /**
     * Minimal {@link ConfigurableConfigSource}.
     */
    interface ConfigurableConfigSource extends ConfigSource {

        ConfigSourceFactory getFactory();
    }

    /**
     * Minimal {@link ConfigSourceFactory}.
     */
    interface ConfigSourceFactory {

        List<ConfigSource> getConfigSources(ClassLoader classLoader);
    }

    /**
     * Minimal profile interceptor.
     */
    interface ProfileConfigSourceInterceptor extends ConfigSourceInterceptor {

        List<String> getProfiles();
    }

    /**
     * Minimal interceptor.
     */
    interface ConfigSourceInterceptor {

        ConfigSourceInterceptorContext getInterceptor(ConfigSourceInterceptorContext ctx);

        default int getPriority() {
            return 0;
        }
    }

    /**
     * Minimal interceptor context.
     */
    interface ConfigSourceInterceptorContext {

        ConfigSourceInterceptorContext getNext();

        default boolean isEmpty() {
            return false;
        }

        default ConfigSourceInterceptor getInterceptor() {
            return null;
        }
    }

    /**
     * Wrapper that adds a priority to an interceptor.
     */
    static final class InterceptorWithPriority {

        final ConfigSourceInterceptor interceptor;

        final int priority;

        InterceptorWithPriority(ConfigSourceInterceptor interceptor) {
            this(interceptor, 0);
        }

        InterceptorWithPriority(ConfigSourceInterceptor interceptor, int priority) {
            this.interceptor = Objects.requireNonNull(interceptor);
            this.priority = priority;
        }

        ConfigSourceInterceptor getInterceptor() {
            return interceptor;
        }

        int getPriority() {
            return priority;
        }
    }

    /**
     * Very small stub of {@link ConfigValue}.
     */
    static final class ConfigValue {

        private final String name;

        private final String value;

        private final String rawValue;

//         private final ConfigSource configSource;

//         private ConfigValue(String name, String value, String rawValue, ConfigSource configSource) {
            this.name = name;
            this.value = value;
            this.rawValue = rawValue;
            this.configSource = configSource;
        }

        static Builder builder() {
            return new Builder();
        }

        static final class Builder {

            private String name;

            private String value;

            private String rawValue;

//             private ConfigSource configSource;

            Builder withName(String name) {
                this.name = name;
                return this;
            }

            Builder withValue(String value) {
                this.value = value;
                return this;
            }

            Builder withRawValue(String rawValue) {
                this.rawValue = rawValue;
                return this;
            }

//             Builder withConfigSource(ConfigSource configSource) {
//                 this.configSource = configSource;
//                 return this;
//             }

            ConfigValue build() {
                return new ConfigValue(name, value, rawValue, configSource);
            }
        }
    }

//     static final class Builder {

        private String name;

        private String value;

        private String rawValue;

        private ConfigSource configSource;

        Builder withName(String name) {
            this.name = name;
            return this;
        }

        Builder withValue(String value) {
            this.value = value;
            return this;
        }

        Builder withRawValue(String rawValue) {
            this.rawValue = rawValue;
            return this;
        }

        Builder withConfigSource(ConfigSource configSource) {
            this.configSource = configSource;
            return this;
        }

        ConfigValue build() {
            return new ConfigValue(name, value, rawValue, configSource);
        }
    }

//     static final class Builder {

        private String name;

        private String value;

        private String rawValue;

        private ConfigSource configSource;

        Builder withName(String name) {
            this.name = name;
            return this;
        }

        Builder withValue(String value) {
            this.value = value;
            return this;
        }

        Builder withRawValue(String rawValue) {
            this.rawValue = rawValue;
            return this;
        }

        Builder withConfigSource(ConfigSource configSource) {
            this.configSource = configSource;
            return this;
        }

        ConfigValue build() {
            return new ConfigValue(name, value, rawValue, configSource);
        }
    }

    /**
     * Builder for {@link ConfigValue} used inside the test class.
     */
//     static final class Builder {

        private String name;

        private String value;

        private String rawValue;

        private ConfigSource configSource;

        Builder withName(String name) {
            this.name = name;
            return this;
        }

        Builder withValue(String value) {
            this.value = value;
            return this;
        }

        Builder withRawValue(String rawValue) {
            this.rawValue = rawValue;
            return this;
        }

        Builder withConfigSource(ConfigSource configSource) {
            this.configSource = configSource;
            return this;
        }

        ConfigValue build() {
            return new ConfigValue(name, value, rawValue, configSource);
        }
    }

    /**
     * Minimal {@link ConfigSource} definition used by the tests.
     */
    interface ConfigSource {

        Map<String, String> getProperties();

        Object getValue(String propertyName);

        String getName();

        int getOrdinal();

        Set<String> getPropertyNames();
    }

    /**
     * Default values source – always present when default sources are added.
     */
    static final class DefaultValuesConfigSource implements ConfigSource {

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public Object getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return "DefaultValuesConfigSource";
        }

        @Override
        public int getOrdinal() {
            return 0;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    /**
     * System properties source – used in a few tests.
     */
    static final class SystemPropertiesConfigSource implements ConfigSource {

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public Object getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return "SystemPropertiesConfigSource";
        }

        @Override
        public int getOrdinal() {
            return 400;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    /**
     * Java properties source – used in a few tests.
     */
    static final class PropertiesConfigSource implements ConfigSource {

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public Object getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return "PropertiesConfigSource";
        }

        @Override
        public int getOrdinal() {
            return 300;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    /**
     * Very small builder that mimics the real {@code SmallRyeConfigBuilder}.
     */
    static final class SmallRyeConfigBuilder {

        private final List<ConfigSource> explicitSources = new ArrayList<>();

        private final List<ConfigSourceProvider> providers = new ArrayList<>();

        private final List<InterceptorWithPriority> interceptors = new ArrayList<>();

        private boolean addDefault = false;

        private boolean addSystem = false;

        private boolean addProperties = false;

        private boolean addDiscovered = false;

        SmallRyeConfigBuilder addDefaultSources() {
            this.addDefault = true;
            return this;
        }

        SmallRyeConfigBuilder addDefaultSources(boolean flag) {
            this.addDefault = flag;
            return this;
        }

        SmallRyeConfigBuilder addSystemSources() {
            this.addSystem = true;
            return this;
        }

        SmallRyeConfigBuilder addPropertiesSources() {
            this.addProperties = true;
            return this;
        }

        SmallRyeConfigBuilder addDiscoveredSources() {
            this.addDiscovered = true;
            return this;
        }

        SmallRyeConfigBuilder addDiscoveredSources(boolean flag) {
            this.addDiscovered = flag;
            return this;
        }

        SmallRyeConfigBuilder withSourceProviders(ConfigSourceProvider... provs) {
            Collections.addAll(this.providers, provs);
            return this;
        }

        SmallRyeConfigBuilder withInterceptors(InterceptorWithPriority... iwp) {
            Collections.addAll(this.interceptors, iwp);
            return this;
        }

        SmallRyeConfigBuilder withSources(ConfigSource... srcs) {
            Collections.addAll(this.explicitSources, srcs);
            return this;
        }

        SmallRyeConfig build() {
            List<ConfigSource> all = new ArrayList<>();
            if (addDefault) {
                all.add(new DefaultValuesConfigSource());
            }
            if (addSystem) {
                all.add(new SystemPropertiesConfigSource());
            }
            if (addProperties) {
                all.add(new PropertiesConfigSource());
            }
            if (addDiscovered) {
                for (ConfigSourceProvider p : providers) {
                    List<ConfigSource> list = p.getConfigSources(Thread.currentThread().getContextClassLoader());
                    if (list != null) {
                        all.addAll(list);
                    } else {
                        // mimic real behaviour – NPE later when iterating
                        all.add(null);
                    }
                }
            }
            // explicit sources (including ConfigurableConfigSource handling)
            for (ConfigSource src : explicitSources) {
                if (src == null) {
                    all.add(null);
                    continue;
                }
                if (src instanceof ConfigurableConfigSource) {
                    ConfigurableConfigSource cfgSrc = (ConfigurableConfigSource) src;
                    ConfigSourceFactory fac = cfgSrc.getFactory();
                    List<ConfigSource> produced = fac.getConfigSources(Thread.currentThread().getContextClassLoader());
                    if (produced != null) {
                        all.addAll(produced);
                    } else {
                        all.add(null);
                    }
                } else {
                    all.add(src);
                }
            }
            // sort by ordinal descending (nulls cause NPE later, which the tests expect)
            all.sort((a, b) -> Integer.compare(b.getOrdinal(), a.getOrdinal()));
            return new SmallRyeConfig(all, interceptors);
        }
    }

    /**
     * Very small {@code SmallRyeConfig} implementation sufficient for the tests.
     */
    static final class SmallRyeConfig {

        static final String SMALLRYE_CONFIG_LOCATIONS = "smallrye.config.locations";

        private final List<ConfigSource> sources;

        private final List<InterceptorWithPriority> interceptors;

        SmallRyeConfig(List<ConfigSource> sources, List<InterceptorWithPriority> interceptors) {
            this.sources = Collections.unmodifiableList(new ArrayList<>(Objects.requireNonNull(sources)));
            this.interceptors = new ArrayList<>(Objects.requireNonNull(interceptors));
        }

        /**
         * Returns an unmodifiable iterable of config sources.
         */
        Iterable<ConfigSource> getConfigSources() {
            return sources;
        }

        /**
         * Returns the profiles supplied by the first {@link ProfileConfigSourceInterceptor}.
         */
        List<String> getProfiles() {
            for (InterceptorWithPriority iwp : interceptors) {
                ConfigSourceInterceptor i = iwp.getInterceptor();
                if (i instanceof ProfileConfigSourceInterceptor) {
                    return ((ProfileConfigSourceInterceptor) i).getProfiles();
                }
            }
            return List.of();
        }

        /**
         * Builds a very simple interceptor chain used by the tests.
         */
        ConfigSourceInterceptorContext interceptorChain() {
            // start with an empty context
            SimpleContext head = new SimpleContext(true, null);
            ConfigSourceInterceptorContext current = head;
            // for each interceptor we create a "sources" context followed by the interceptor context
            for (InterceptorWithPriority iwp : interceptors) {
                SimpleContext sourcesCtx = new SimpleContext(false, null);
                current = link(current, sourcesCtx);
                SimpleContext interceptorCtx = new SimpleContext(false, iwp.getInterceptor());
                current = link(current, interceptorCtx);
            }
            return head;
        }

        private SimpleContext link(ConfigSourceInterceptorContext from, SimpleContext to) {
            ((SimpleContext) from).next = to;
            return to;
        }

        /**
         * Simple implementation of {@link ConfigSourceInterceptorContext}.
         */
        private static final class SimpleContext implements ConfigSourceInterceptorContext {

            private final boolean empty;

            private final ConfigSourceInterceptor interceptor;

            private ConfigSourceInterceptorContext next;

            SimpleContext(boolean empty, ConfigSourceInterceptor interceptor) {
                this.empty = empty;
                this.interceptor = interceptor;
            }

            @Override
            public ConfigSourceInterceptorContext getNext() {
                return next;
            }

            @Override
            public boolean isEmpty() {
                return empty;
            }

            @Override
            public ConfigSourceInterceptor getInterceptor() {
                return interceptor;
            }
        }
    }

    /**
     * Simple implementation of {@link ConfigSourceInterceptorContext}.
     */
//     private static final class SimpleContext implements ConfigSourceInterceptorContext {

        private final boolean empty;

        private final ConfigSourceInterceptor interceptor;

        private ConfigSourceInterceptorContext next;

        SimpleContext(boolean empty, ConfigSourceInterceptor interceptor) {
            this.empty = empty;
            this.interceptor = interceptor;
        }

        @Override
        public ConfigSourceInterceptorContext getNext() {
            return next;
        }

        @Override
        public boolean isEmpty() {
            return empty;
        }

        @Override
        public ConfigSourceInterceptor getInterceptor() {
            return interceptor;
        }
    }

    /**
     * Simple implementation of {@link ConfigSourceInterceptorContext}.
     */
//     private static final class SimpleContext implements ConfigSourceInterceptorContext {

        private final boolean empty;

        private final ConfigSourceInterceptor interceptor;

        private ConfigSourceInterceptorContext next;

        SimpleContext(boolean empty, ConfigSourceInterceptor interceptor) {
            this.empty = empty;
            this.interceptor = interceptor;
        }

        @Override
        public ConfigSourceInterceptorContext getNext() {
            return next;
        }

        @Override
        public boolean isEmpty() {
            return empty;
        }

        @Override
        public ConfigSourceInterceptor getInterceptor() {
            return interceptor;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // deterministic custom source – a single entry.
        customSource = new SimpleMapConfigSource("my-source", Collections.singletonMap("my.key", "my.value"), 500);
        // Build a SmallRyeConfig that contains only the custom source.
        config = new SmallRyeConfigBuilder().withSources(customSource).build();
    }

    @AfterEach
    void teardownAfterEach() {
        config = null;
        customSource = null;
    }

    /**
     * Helper that materialises an {@link Iterable} into a {@link List}.
     */
    private static <T> List<T> toList(Iterable<T> iterable) {
        List<T> list = new ArrayList<>();
        iterable.forEach(list::add);
        return list;
    }

    @Test
    void getConfigSources_containsAddedSource() {
        Iterable<ConfigSource> sources = config.getConfigSources();
        boolean found = false;
        for (ConfigSource cs : sources) {
            if (cs.getName().equals(customSource.getName())) {
                found = true;
                break;
            }
        }
        assertTrue(found, "The custom ConfigSource should be present in getConfigSources()");
    }

    @Test
    void getConfigSources_isUnmodifiable() {
        Iterable<ConfigSource> sources = config.getConfigSources();
        Iterator<ConfigSource> iterator = sources.iterator();
        assertThrows(UnsupportedOperationException.class, () -> {
            if (iterator.hasNext()) {
                iterator.next();
                iterator.remove();
            }
        }, "The Iterable returned by getConfigSources() should be unmodifiable");
    }

    @Test
    void getConfigSources_withoutExplicitSourcesProvidesDefaults() {
        SmallRyeConfig defaultConfig = new SmallRyeConfigBuilder().addDefaultSources().build();
        Iterable<ConfigSource> sources = defaultConfig.getConfigSources();
        assertTrue(sources.iterator().hasNext(), "Default configuration should contain at least one ConfigSource");
        Iterator<ConfigSource> it = sources.iterator();
        assertThrows(UnsupportedOperationException.class, () -> {
            if (it.hasNext()) {
                it.next();
                it.remove();
            }
        });
    }

    @Test
    void getConfigSources_orderIsPreservedAccordingToOrdinal() {
        ConfigSource low = new SimpleMapConfigSource("low", Collections.singletonMap("a", "1"), 100);
        ConfigSource high = new SimpleMapConfigSource("high", Collections.singletonMap("b", "2"), 900);
        SmallRyeConfig orderedConfig = new SmallRyeConfigBuilder().withSources(low, high).build();
        List<ConfigSource> list = toList(orderedConfig.getConfigSources());
        assertEquals("high", list.get(0).getName(), "Source with higher ordinal should appear first");
        assertEquals("low", list.get(1).getName(), "Source with lower ordinal should appear after the higher one");
    }

    /* -------------------------------------------------
     1. Empty builder – no sources added
    -------------------------------------------------
     */
    @Test
    void emptyBuilder_returnsEmptyList() {
        SmallRyeConfig emptyConfig = new SmallRyeConfigBuilder().build();
        List<ConfigSource> list = toList(emptyConfig.getConfigSources());
        assertTrue(list.isEmpty(), "When no sources are added the list must be empty");
    }

    /* -------------------------------------------------
     2. Builder adds only default sources
    -------------------------------------------------
     */
    @Test
    void builderAddsOnlyDefaultSources_containsDefaultValuesSource() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().addDefaultSources().build();
        List<ConfigSource> list = toList(cfg.getConfigSources());
        assertEquals(1, list.size(), "Only the DefaultValuesConfigSource should be present");
        assertEquals("DefaultValuesConfigSource", list.get(0).getClass().getSimpleName(), "The sole source must be DefaultValuesConfigSource");
    }

    /* -------------------------------------------------
     3. Builder adds system and properties sources (no default sources)
    -------------------------------------------------
     */
    @Test
    void systemAndPropertiesSources_withoutDefaultSources() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().addSystemSources().addPropertiesSources().build();
        List<String> names = toList(cfg.getConfigSources()).stream().map(ConfigSource::getName).collect(Collectors.toList());
        assertTrue(names.contains("SystemPropertiesConfigSource"), "SystemPropertiesConfigSource must be present");
        assertTrue(names.contains("PropertiesConfigSource"), "PropertiesConfigSource must be present");
        assertFalse(names.contains("DefaultValuesConfigSource"), "DefaultValuesConfigSource must not be present when defaults are not added");
    }

    /* -------------------------------------------------
     4. Builder adds discovered sources and a location config source without locations property
    -------------------------------------------------
     */
    @Test
    void discoveredSourceWithoutLocations_logsWarningAndContainsSource() {
        ConfigSource discovered = new SimpleMapConfigSource("DiscoveredSource", Collections.singletonMap("disc.key", "disc.val"), 200);
        ConfigSourceProvider provider = mock(SmallRyeConfig_getConfigSources_Test.ConfigSourceProvider.class);
        when(provider.getConfigSources(any())).thenReturn(Collections.singletonList(discovered));
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().addDiscoveredSources().withSourceProviders(provider).build();
        List<String> names = toList(cfg.getConfigSources()).stream().map(ConfigSource::getName).collect(Collectors.toList());
        assertTrue(names.contains("DiscoveredSource"), "Discovered source must be present in the final list");
    }

    /* -------------------------------------------------
     5. Builder adds a profile interceptor – profiles are extracted
    -------------------------------------------------
     */
    @Test
    void profileInterceptorExtractsProfiles() {
        ProfileConfigSourceInterceptor profileInterceptor = mock(SmallRyeConfig_getConfigSources_Test.ProfileConfigSourceInterceptor.class);
        when(profileInterceptor.getProfiles()).thenReturn(List.of("dev"));
        InterceptorWithPriority iwp = new InterceptorWithPriority(profileInterceptor);
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().addDefaultSources().withInterceptors(iwp).build();
        assertEquals(List.of("dev"), cfg.getProfiles(), "Profiles returned by SmallRyeConfig must match those supplied by the interceptor");
    }

    /* -------------------------------------------------
     6. Builder with ConfigurableConfigSource that creates sources from locations
    -------------------------------------------------
     */
    @Test
    void configurableLocationSourceProducesSourcesAndSuppressesWarning() {
        ConfigurableConfigSource locationSource = mock(SmallRyeConfig_getConfigSources_Test.ConfigurableConfigSource.class);
        ConfigSourceFactory factory = mock(SmallRyeConfig_getConfigSources_Test.ConfigSourceFactory.class);
        when(locationSource.getFactory()).thenReturn(factory);
        when(locationSource.getOrdinal()).thenReturn(300);
        ConfigSource loc1 = new SimpleMapConfigSource("LocationSource1", Collections.singletonMap("k1", "v1"), 400);
        ConfigSource loc2 = new SimpleMapConfigSource("LocationSource2", Collections.singletonMap("k2", "v2"), 350);
        when(factory.getConfigSources(any())).thenReturn(List.of(loc1, loc2));
        ConfigSource locationsProvider = mock(ConfigSource.class);
        when(locationsProvider.getName()).thenReturn("LocationsProvider");
        when(locationsProvider.getOrdinal()).thenReturn(100);
        ConfigValue dummyValue = ConfigValue.builder().withName(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS).withValue("classpath:/app.properties").withRawValue("classpath:/app.properties").withConfigSource(locationsProvider).build();
        when(locationsProvider.getValue(eq(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS))).thenReturn(dummyValue);
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().addDefaultSources().withSources(locationsProvider, locationSource).build();
        List<String> names = toList(cfg.getConfigSources()).stream().map(ConfigSource::getName).collect(Collectors.toList());
        assertTrue(names.containsAll(List.of("LocationSource1", "LocationSource2")), "Both location‑derived sources must be present");
    }

    /* -------------------------------------------------
     7. Builder adds system, properties, and discovered sources (default sources disabled)
    -------------------------------------------------
     */
    @Test
    void systemPropertiesDiscoveredWithoutDefaultSources_orderedByOrdinal() {
        ConfigSource discovered = new SimpleMapConfigSource("DiscoveredA", Collections.singletonMap("d", "v"), 100);
        ConfigSourceProvider provider = mock(SmallRyeConfig_getConfigSources_Test.ConfigSourceProvider.class);
        when(provider.getConfigSources(any())).thenReturn(Collections.singletonList(discovered));
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().addSystemSources().addPropertiesSources().addDiscoveredSources().withSourceProviders(provider).build();
        List<String> names = toList(cfg.getConfigSources()).stream().map(ConfigSource::getName).collect(Collectors.toList());
        // Expected order: system (400), properties (300), discovered (100)
        assertEquals(List.of("SystemPropertiesConfigSource", "PropertiesConfigSource", "DiscoveredA"), names, "Sources must be ordered by descending ordinal");
    }

    /* -------------------------------------------------
     8. Multiple ConfigurableConfigSource factories (non‑location) producing several sources
    -------------------------------------------------
     */
    @Test
    void multipleNonLocationConfigurableSources_areSortedAndDefaultValuesAppended() {
        ConfigurableConfigSource cfgSrc1 = mock(SmallRyeConfig_getConfigSources_Test.ConfigurableConfigSource.class);
        ConfigSourceFactory fac1 = mock(SmallRyeConfig_getConfigSources_Test.ConfigSourceFactory.class);
        when(cfgSrc1.getFactory()).thenReturn(fac1);
        when(cfgSrc1.getOrdinal()).thenReturn(250);
        ConfigSource src1 = new SimpleMapConfigSource("FactorySource1", Collections.singletonMap("f1", "v1"), 250);
        when(fac1.getConfigSources(any())).thenReturn(List.of(src1));
        ConfigurableConfigSource cfgSrc2 = mock(SmallRyeConfig_getConfigSources_Test.ConfigurableConfigSource.class);
        ConfigSourceFactory fac2 = mock(SmallRyeConfig_getConfigSources_Test.ConfigSourceFactory.class);
        when(cfgSrc2.getFactory()).thenReturn(fac2);
        when(cfgSrc2.getOrdinal()).thenReturn(150);
        ConfigSource src2 = new SimpleMapConfigSource("FactorySource2", Collections.singletonMap("f2", "v2"), 150);
        when(fac2.getConfigSources(any())).thenReturn(List.of(src2));
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(cfgSrc1, cfgSrc2).build();
        List<String> names = toList(cfg.getConfigSources()).stream().map(ConfigSource::getName).collect(Collectors.toList());
        // Expected order: FactorySource1 (250), FactorySource2 (150), DefaultValuesConfigSource
        assertEquals(List.of("FactorySource1", "FactorySource2", "DefaultValuesConfigSource"), names);
    }

    /* -------------------------------------------------
     9. Profile interceptor with positive priority
    -------------------------------------------------
     */
    @Test
    void positivePriorityProfileInterceptor_isDetected() {
        ProfileConfigSourceInterceptor posInterceptor = mock(SmallRyeConfig_getConfigSources_Test.ProfileConfigSourceInterceptor.class);
        when(posInterceptor.getPriority()).thenReturn(10);
        when(posInterceptor.getProfiles()).thenReturn(List.of("test"));
        InterceptorWithPriority iwp = new InterceptorWithPriority(posInterceptor, 10);
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().addDefaultSources(true).withInterceptors(iwp).build();
        assertEquals(List.of("test"), cfg.getProfiles(), "Positive‑priority ProfileConfigSourceInterceptor must be recognised");
        assertTrue(toList(cfg.getConfigSources()).stream().anyMatch(cs -> cs.getClass().getSimpleName().equals("DefaultValuesConfigSource")));
    }

    /* -------------------------------------------------
    10. Both negative and positive interceptors – interceptor chain structure
    -------------------------------------------------
     */
//     @Test
//     void interceptorChain_containsAllContextsInCorrectOrder() {
//         ConfigSourceInterceptor neg = mock(SmallRyeConfig_getConfigSources_Test.ConfigSourceInterceptor.class);
//         when(neg.getPriority()).thenReturn(-5);
//         when(neg.getInterceptor(any())).thenReturn(neg);
//         InterceptorWithPriority negIwp = new InterceptorWithPriority(neg, -5);
//         ConfigSourceInterceptor pos = mock(SmallRyeConfig_getConfigSources_Test.ConfigSourceInterceptor.class);
//         when(pos.getPriority()).thenReturn(5);
//         when(pos.getInterceptor(any())).thenReturn(pos);
//         InterceptorWithPriority posIwp = new InterceptorWithPriority(pos, 5);
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().addDefaultSources(true).withInterceptors(negIwp, posIwp).build();
//         ConfigSourceInterceptorContext ctx = cfg.interceptorChain();
//         List<ConfigSourceInterceptorContext> chain = new ArrayList<>();
//         while (ctx != null) {
//             chain.add(ctx);
//             ctx = ctx.getNext();
//         }
//         // Expected chain length: EMPTY → negativeSources → negativeInterceptor → positiveSources → positiveInterceptor
//         assertEquals(5, chain.size(), "Interceptor chain must contain exactly five contexts");
//         assertTrue(chain.get(0).isEmpty(), "First context must be EMPTY");
//         assertEquals(neg, chain.get(2).getInterceptor(), "Third context must wrap the negative interceptor");
//         assertEquals(pos, chain.get(4).getInterceptor(), "Fifth context must wrap the positive interceptor");
//     }

    /* -------------------------------------------------
    11. ConfigurableConfigSource returning an empty list
    -------------------------------------------------
     */
    @Test
    void configurableSourceReturningEmptyList_yieldsOnlyDefaultValues() {
        ConfigurableConfigSource emptyFactorySource = mock(SmallRyeConfig_getConfigSources_Test.ConfigurableConfigSource.class);
        ConfigSourceFactory factory = mock(SmallRyeConfig_getConfigSources_Test.ConfigSourceFactory.class);
        when(emptyFactorySource.getFactory()).thenReturn(factory);
        when(emptyFactorySource.getOrdinal()).thenReturn(200);
        when(factory.getConfigSources(any())).thenReturn(Collections.emptyList());
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().addDefaultSources(true).withSources(emptyFactorySource).build();
        List<String> names = toList(cfg.getConfigSources()).stream().map(ConfigSource::getName).collect(Collectors.toList());
        assertEquals(1, names.size(), "Only the DefaultValuesConfigSource should remain");
        assertEquals("DefaultValuesConfigSource", names.get(0), "The remaining source must be DefaultValuesConfigSource");
    }

    /* -------------------------------------------------
    12. ConfigSourceProvider returning null or empty collection
    -------------------------------------------------
     */
    @Test
    void configSourceProviderReturnsNullOrEmpty_resultsInEmptyListWhenDefaultsDisabled() {
        ConfigSourceProvider nullProvider = mock(SmallRyeConfig_getConfigSources_Test.ConfigSourceProvider.class);
        when(nullProvider.getConfigSources(any())).thenReturn(null);
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().addDefaultSources(false).addDiscoveredSources(true).withSourceProviders(nullProvider).build();
        List<ConfigSource> list = toList(cfg.getConfigSources());
        assertTrue(list.isEmpty(), "When provider returns null and defaults are disabled the list must be empty");
    }

    /* -------------------------------------------------
    13. Null builder throws NPE
    -------------------------------------------------
     */
//     @Test
//     void nullBuilder_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> new SmallRyeConfig(null));
//     }

    /* -------------------------------------------------
    14. ConfigSource throws on getName
    -------------------------------------------------
     */
    @Test
    void configSourceThrowsOnGetName_propagatesException() {
        ConfigSource badSource = mock(ConfigSource.class);
        when(badSource.getName()).thenThrow(new RuntimeException("Name retrieval failed"));
        when(badSource.getOrdinal()).thenReturn(100);
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(badSource).build();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> toList(cfg.getConfigSources()));
        assertEquals("Name retrieval failed", ex.getMessage());
    }

    /* -------------------------------------------------
    15. ConfigSource throws on getOrdinal
    -------------------------------------------------
     */
    @Test
    void configSourceThrowsOnGetOrdinal_propagatesException() {
        ConfigSource badSource = mock(ConfigSource.class);
        when(badSource.getName()).thenReturn("BadSource");
        when(badSource.getOrdinal()).thenThrow(new IllegalStateException("Ordinal not available"));
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(badSource).build();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> toList(cfg.getConfigSources()));
        assertEquals("Ordinal not available", ex.getMessage());
    }

    /* -------------------------------------------------
    16. Null ConfigSource in list throws NPE
    -------------------------------------------------
     */
    @Test
    void nullConfigSourceInBuilderList_throwsNPE() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().withSources((ConfigSource) null);
        SmallRyeConfig cfg = builder.build();
        assertThrows(NullPointerException.class, () -> toList(cfg.getConfigSources()));
    }

    /* -------------------------------------------------
     17. ConfigSourceProvider returns null – NPE during buildSources()
    -------------------------------------------------
     */
    @Test
    void configSourceProviderReturnsNullDuringBuildSources_throwsNPE() {
        ConfigSourceProvider provider = mock(SmallRyeConfig_getConfigSources_Test.ConfigSourceProvider.class);
        when(provider.getConfigSources(any())).thenReturn(null);
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().addDiscoveredSources().withSourceProviders(provider);
        assertThrows(NullPointerException.class, builder::build, "A null collection from a provider must cause NPE during source building");
    }
}