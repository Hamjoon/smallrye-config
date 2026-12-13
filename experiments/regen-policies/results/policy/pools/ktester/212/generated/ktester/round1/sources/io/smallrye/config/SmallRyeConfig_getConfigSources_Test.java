package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import io.smallrye.config.common.MapBackedConfigSource;
import static org.mockito.Mockito.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import io.smallrye.config._private.ConfigLogging;
import static org.mockito.ArgumentMatchers.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
// import org.eclipse.microprofile.config.spi.ConfigSourceFactory;
// import org.eclipse.microprofile.config.spi.ConfigSourceContext;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getConfigSources_Test {

    private SmallRyeConfig config;

    private static final String SMALLRYE_CONFIG_LOCATIONS = SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS;

    /**
     * Very small {@link ConfigSource} implementation used in most tests.
     */
    private static class SimpleConfigSource implements ConfigSource {

        private final String name;

        private final int ordinal;

        private final Map<String, String> props;

        SimpleConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = new HashMap<>(props);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(props);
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
            return Collections.unmodifiableSet(props.keySet());
        }
    }

    /**
     * Minimal {@link ConfigurableConfigSource} implementation.
     */
    private static class SimpleConfigurableConfigSource extends ConfigurableConfigSource {

        private final String name;

        private final int ordinal;

        SimpleConfigurableConfigSource(String name, int ordinal, ConfigSourceFactory factory) {
            super(factory);
            this.name = name;
            this.ordinal = ordinal;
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
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String key) {
            return null;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    /**
     * Marker interface used by the real code – we only need the type.
     */
    private interface ProfileConfigSourceFactory extends ConfigSourceFactory {
    }

    /**
     * Dummy {@link ConfigSourceFactory} that creates a single {@link SimpleConfigSource}.
     */
    private static class DummyFactory implements ConfigSourceFactory {

        private final SimpleConfigSource produced;

        DummyFactory(SimpleConfigSource produced) {
            this.produced = produced;
        }

        @Override
        public List<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return List.of(produced);
        }
    }

    /**
     * Dummy {@link ConfigSourceFactory} that pretends to be a profile factory.
     */
    private static class DummyProfileFactory implements ProfileConfigSourceFactory {

        private final List<SimpleConfigSource> produced;

        DummyProfileFactory(List<SimpleConfigSource> produced) {
            this.produced = produced;
        }

        @Override
        public List<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return new ArrayList<>(produced);
        }
    }

    /**
     * Simple {@link ConfigSourceInterceptor} that also implements the profile‑interceptor marker.
     */
    private static class DummyProfileInterceptor extends ProfileConfigSourceInterceptor {

        private final List<String> profiles;

        DummyProfileInterceptor(List<String> profiles) {
            super(profiles);
            this.profiles = List.copyOf(profiles);
        }

        @Override
        public List<String> getProfiles() {
            return profiles;
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }

        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            return Collections.emptyIterator();
        }

        @Override
        public ConfigSourceInterceptorContext getNext() {
            return null;
        }
    }

    /**
     * Simple {@link ConfigSourceInterceptor} used for negative/positive priority tests.
     */
    private static class DummyInterceptor implements ConfigSourceInterceptor {

        private final String id;

        DummyInterceptor(String id) {
            this.id = id;
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }

        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            return Collections.emptyIterator();
        }

        @Override
        public ConfigSourceInterceptorContext getNext() {
            return null;
        }

        @Override
        public String toString() {
            return "DummyInterceptor{id='" + id + "'}";
        }
    }

    /**
     * Build a {@link SmallRyeConfig} instance that contains a single
     * user‑provided {@link ConfigSource}.  All default, system and discovered
     * sources are disabled so the result set is deterministic.
     */
    @BeforeEach
    void setupBeforeEach() {
        ConfigSource userSource = new SimpleConfigSource("user-source", 100, Map.of("user.prop", "userValue"));
        ConfigSource customSource = new SimpleConfigSource("custom-source", 200, Map.of("custom.prop", "customValue"));
        config = new SmallRyeConfigBuilder().withSources(userSource, customSource).build();
    }

    @AfterEach
    void teardownAfterEach() {
        config = null;
    }

    /**
     * Instantiates the private {@code ConfigSources} inner class using reflection.
     *
     * @param builder a mock {@link SmallRyeConfigBuilder} configured for the test
     * @return the newly created {@code ConfigSources} instance
     */
    private Object createConfigSources(SmallRyeConfigBuilder builder) throws Exception {
        Class<?> inner = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources");
        Constructor<?> ctor = inner.getDeclaredConstructor(SmallRyeConfigBuilder.class);
        ctor.setAccessible(true);
        return ctor.newInstance(builder);
    }

    /**
     * Extracts the {@code getInterceptorChain()} result from a {@code ConfigSources} instance.
     */
    private ConfigSourceInterceptorContext getInterceptorChain(Object configSources) throws Exception {
        return (ConfigSourceInterceptorContext) configSources.getClass().getDeclaredMethod("getInterceptorChain").invoke(configSources);
    }

    private static Object getField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    void getConfigSources_shouldContainAllAddedSources() {
        Iterable<ConfigSource> sources = config.getConfigSources();
        boolean foundUser = false;
        boolean foundCustom = false;
        for (ConfigSource cs : sources) {
            if ("userValue".equals(cs.getValue("user.prop"))) {
                foundUser = true;
            }
            if ("customValue".equals(cs.getValue("custom.prop"))) {
                foundCustom = true;
            }
        }
        assertTrue(foundUser, "User‑provided source should be present");
        assertTrue(foundCustom, "Custom source should be present");
    }

    @Test
    void getConfigSources_byType_shouldFilterCorrectly() {
        Iterable<ConfigSource> filtered = config.getConfigSources(MapBackedConfigSource.class);
        int count = 0;
        for (ConfigSource cs : filtered) {
            assertTrue(cs instanceof MapBackedConfigSource, "Returned source must be of the requested type");
            assertEquals("custom-source", cs.getName(), "The only source of this type should be the custom one");
            count++;
        }
        assertEquals(1, count, "Exactly one source of the requested type should be present");
    }

    @Test
    void getConfigSource_byName_shouldReturnOptionalWhenPresent() {
        String expectedName = "custom-source";
        Optional<ConfigSource> opt = config.getConfigSource(expectedName);
        assertTrue(opt.isPresent(), "ConfigSource with the given name must be present");
        assertEquals(expectedName, opt.get().getName());
    }

    @Test
    void getConfigSource_byName_shouldReturnEmptyWhenAbsent() {
        String unknown = "non‑existent";
        Optional<ConfigSource> opt = config.getConfigSource(unknown);
        assertTrue(opt.isEmpty(), "No ConfigSource should be returned for an unknown name");
    }

    /**
     * Extracts the {@code getSources()} result from a {@code ConfigSources} instance.
     */
    @SuppressWarnings("unchecked")
    private List<ConfigSource> getSources(Object configSources) throws Exception {
        return (List<ConfigSource>) configSources.getClass().getDeclaredMethod("getSources").invoke(configSources);
    }

    /**
     * Extracts the {@code getProfiles()} result from a {@code ConfigSources} instance.
     */
    @SuppressWarnings("unchecked")
    private List<String> getProfiles(Object configSources) throws Exception {
        return (List<String>) configSources.getClass().getDeclaredMethod("getProfiles").invoke(configSources);
    }

    @Test
    void minimalBuilder_onlyDefaultValuesSource() throws Exception {
        SmallRyeConfigBuilder builder = mock(SmallRyeConfigBuilder.class);
        when(builder.getSources()).thenReturn(Collections.emptyList());
        when(builder.getSourceProviders()).thenReturn(Collections.emptyList());
        when(builder.isAddDiscoveredSources()).thenReturn(false);
        when(builder.isAddDefaultSources()).thenReturn(false);
        when(builder.isAddSystemSources()).thenReturn(false);
        when(builder.isAddPropertiesSources()).thenReturn(false);
        when(builder.isAddDiscoveredInterceptors()).thenReturn(false);
        when(builder.isAddDefaultInterceptors()).thenReturn(false);
        when(builder.discoverSources()).thenReturn(Collections.emptyList());
        when(builder.getDefaultSources()).thenReturn(Collections.emptyList());
        when(builder.getSystemSources()).thenReturn(Collections.emptyList());
        when(builder.getPropertiesSources()).thenReturn(Collections.emptyList());
        when(builder.getInterceptors()).thenReturn(Collections.emptyList());
        when(builder.discoverInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultValues()).thenReturn(Collections.emptyMap());
        Object configSources = createConfigSources(builder);
        List<ConfigSource> sources = getSources(configSources);
        assertEquals(1, sources.size(), "Exactly one source should be present");
        assertEquals("DefaultValuesConfigSource", sources.get(0).getName(), "The only source must be the default‑values source");
        assertTrue(getProfiles(configSources).isEmpty(), "No profiles should be present");
    }

    @Test
    void builderWithDefaultSourcesOnly() throws Exception {
        ConfigSource defA = new SimpleConfigSource("DefaultSourceA", 100, Map.of());
        ConfigSource defB = new SimpleConfigSource("DefaultSourceB", 200, Map.of());
        SmallRyeConfigBuilder builder = mock(SmallRyeConfigBuilder.class);
        when(builder.getSources()).thenReturn(Collections.emptyList());
        when(builder.getSourceProviders()).thenReturn(Collections.emptyList());
        when(builder.isAddDiscoveredSources()).thenReturn(false);
        when(builder.isAddDefaultSources()).thenReturn(true);
        when(builder.isAddSystemSources()).thenReturn(false);
        when(builder.isAddPropertiesSources()).thenReturn(false);
        when(builder.isAddDiscoveredInterceptors()).thenReturn(false);
        when(builder.isAddDefaultInterceptors()).thenReturn(false);
        when(builder.discoverSources()).thenReturn(Collections.emptyList());
        when(builder.getDefaultSources()).thenReturn(List.of(defA, defB));
        when(builder.getSystemSources()).thenReturn(Collections.emptyList());
        when(builder.getPropertiesSources()).thenReturn(Collections.emptyList());
        when(builder.getInterceptors()).thenReturn(Collections.emptyList());
        when(builder.discoverInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultValues()).thenReturn(Collections.emptyMap());
        Object configSources = createConfigSources(builder);
        List<ConfigSource> sources = getSources(configSources);
        List<String> expectedNames = List.of("DefaultSourceB", "DefaultSourceA", "DefaultValuesConfigSource");
        List<String> actualNames = sources.stream().map(ConfigSource::getName).collect(Collectors.toList());
        assertEquals(expectedNames, actualNames, "Sources must be ordered by descending ordinal");
    }

    @Test
    void discoveredSources_withoutLocations_logging() throws Exception {
        ConfigSource discovered = new SimpleConfigSource("DiscoveredSource1", 300, Map.of());
        SmallRyeConfigBuilder builder = mock(SmallRyeConfigBuilder.class);
        when(builder.getSources()).thenReturn(Collections.emptyList());
        when(builder.getSourceProviders()).thenReturn(Collections.emptyList());
        when(builder.isAddDiscoveredSources()).thenReturn(true);
        when(builder.isAddDefaultSources()).thenReturn(false);
        when(builder.isAddSystemSources()).thenReturn(false);
        when(builder.isAddPropertiesSources()).thenReturn(false);
        when(builder.isAddDiscoveredInterceptors()).thenReturn(false);
        when(builder.isAddDefaultInterceptors()).thenReturn(false);
        when(builder.discoverSources()).thenReturn(List.of(discovered));
        when(builder.getDefaultSources()).thenReturn(Collections.emptyList());
        when(builder.getSystemSources()).thenReturn(Collections.emptyList());
        when(builder.getPropertiesSources()).thenReturn(Collections.emptyList());
        when(builder.getInterceptors()).thenReturn(Collections.emptyList());
        when(builder.discoverInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultValues()).thenReturn(Collections.emptyMap());
        // Mock the static logger by directly assigning a mock instance
        ConfigLogging dummyLog = mock(ConfigLogging.class);
        ConfigLogging.log = dummyLog;
        Object configSources = createConfigSources(builder);
        List<ConfigSource> sources = getSources(configSources);
        List<String> names = sources.stream().map(ConfigSource::getName).collect(Collectors.toList());
        assertEquals(List.of("DiscoveredSource1", "DefaultValuesConfigSource"), names, "Discovered source plus default‑values source must be present");
        // verify that the warning about missing locations was emitted
        verify(dummyLog, times(1)).configLocationsNotFound(eq(SMALLRYE_CONFIG_LOCATIONS), isNull());
    }

    @Test
    void profileSourceHandling_andProfileInterceptor() throws Exception {
        SimpleConfigSource profileA = new SimpleConfigSource("profile-A", 400, Map.of("p.a", "v"));
        SimpleConfigSource profileB = new SimpleConfigSource("profile-B", 350, Map.of("p.b", "v"));
        ConfigSourceFactory profileFactory = new DummyProfileFactory(List.of(profileA, profileB));
        ConfigurableConfigSource profileFactorySource = new SimpleConfigurableConfigSource("ProfileFactorySource", 300, profileFactory);
        ConfigSourceInterceptor profileInterceptor = new DummyProfileInterceptor(List.of("dev", "test"));
        SmallRyeConfigBuilder builder = mock(SmallRyeConfigBuilder.class);
        when(builder.getSources()).thenReturn(List.of(profileFactorySource));
        when(builder.getSourceProviders()).thenReturn(Collections.emptyList());
        when(builder.isAddDiscoveredSources()).thenReturn(false);
        when(builder.isAddDefaultSources()).thenReturn(false);
        when(builder.isAddSystemSources()).thenReturn(false);
        when(builder.isAddPropertiesSources()).thenReturn(false);
        when(builder.isAddDiscoveredInterceptors()).thenReturn(false);
        when(builder.isAddDefaultInterceptors()).thenReturn(false);
        when(builder.discoverSources()).thenReturn(Collections.emptyList());
        when(builder.getDefaultSources()).thenReturn(Collections.emptyList());
        when(builder.getSystemSources()).thenReturn(Collections.emptyList());
        when(builder.getPropertiesSources()).thenReturn(Collections.emptyList());
        when(builder.getInterceptors()).thenReturn((List) List.of(profileInterceptor));
        when(builder.discoverInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultValues()).thenReturn(Collections.emptyMap());
        Object configSources = createConfigSources(builder);
        List<ConfigSource> sources = getSources(configSources);
        List<String> sourceNames = sources.stream().map(ConfigSource::getName).collect(Collectors.toList());
        List<String> expected = List.of("profile-A", "profile-B", "ProfileFactorySource", "DefaultValuesConfigSource");
        assertEquals(expected, sourceNames, "Profile sources must be ordered before the original source");
        List<String> profiles = getProfiles(configSources);
        assertEquals(List.of("dev", "test"), profiles, "Profiles reported by the interceptor must be returned");
    }

    @Test
    void negativeAndPositivePriorityInterceptors() throws Exception {
        DummyInterceptor neg = new DummyInterceptor("neg");
        DummyInterceptor pos = new DummyInterceptor("pos");
        SmallRyeConfigBuilder builder = mock(SmallRyeConfigBuilder.class);
        when(builder.getSources()).thenReturn(Collections.emptyList());
        when(builder.getSourceProviders()).thenReturn(Collections.emptyList());
        when(builder.isAddDiscoveredSources()).thenReturn(false);
        when(builder.isAddDefaultSources()).thenReturn(false);
        when(builder.isAddSystemSources()).thenReturn(false);
        when(builder.isAddPropertiesSources()).thenReturn(false);
        when(builder.isAddDiscoveredInterceptors()).thenReturn(false);
        when(builder.isAddDefaultInterceptors()).thenReturn(false);
        when(builder.discoverSources()).thenReturn(Collections.emptyList());
        when(builder.getDefaultSources()).thenReturn(Collections.emptyList());
        when(builder.getSystemSources()).thenReturn(Collections.emptyList());
        when(builder.getPropertiesSources()).thenReturn(Collections.emptyList());
        when(builder.getInterceptors()).thenReturn((List) List.of(neg, pos));
        when(builder.discoverInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultValues()).thenReturn(Collections.emptyMap());
        Object configSources = createConfigSources(builder);
        List<ConfigSource> sources = getSources(configSources);
        assertEquals(1, sources.size(), "Only the DefaultValuesConfigSource should be present");
        assertEquals("DefaultValuesConfigSource", sources.get(0).getName());
        ConfigSourceInterceptorContext chain = getInterceptorChain(configSources);
        int negCount = 0, posCount = 0, total = 0;
        ConfigSourceInterceptorContext current = chain;
        while (current != null) {
            ConfigSourceInterceptor interceptor = (ConfigSourceInterceptor) getField(current, "interceptor");
            if (interceptor == neg) {
                negCount++;
            } else if (interceptor == pos) {
                posCount++;
            }
            total++;
            current = (ConfigSourceInterceptorContext) getField(current, "next");
        }
        assertEquals(1, negCount, "Exactly one negative interceptor must be present");
        assertEquals(1, posCount, "Exactly one positive interceptor must be present");
        assertTrue(total >= 2, "Chain should contain at least start and end elements");
    }

    @Test
    void locationBasedFactory_countsSourcesFromLocations() throws Exception {
        SimpleConfigSource locA = new SimpleConfigSource("LocationSourceA", 600, Map.of());
        SimpleConfigSource locB = new SimpleConfigSource("LocationSourceB", 550, Map.of());
        ConfigSourceFactory locationFactory = new DummyFactory(locA);
        ConfigurableConfigSource factorySource1 = new SimpleConfigurableConfigSource("LocationFactorySource1", 500, locationFactory);
        ConfigurableConfigSource factorySource2 = new SimpleConfigurableConfigSource("LocationFactorySource2", 490, locationFactory);
        SmallRyeConfigBuilder builder = mock(SmallRyeConfigBuilder.class);
        when(builder.getSources()).thenReturn(List.of(factorySource1, factorySource2));
        when(builder.getSourceProviders()).thenReturn(Collections.emptyList());
        when(builder.isAddDiscoveredSources()).thenReturn(false);
        when(builder.isAddDefaultSources()).thenReturn(false);
        when(builder.isAddSystemSources()).thenReturn(false);
        when(builder.isAddPropertiesSources()).thenReturn(false);
        when(builder.isAddDiscoveredInterceptors()).thenReturn(false);
        when(builder.isAddDefaultInterceptors()).thenReturn(false);
        when(builder.discoverSources()).thenReturn(Collections.emptyList());
        when(builder.getDefaultSources()).thenReturn(Collections.emptyList());
        when(builder.getSystemSources()).thenReturn(Collections.emptyList());
        when(builder.getPropertiesSources()).thenReturn(Collections.emptyList());
        when(builder.getInterceptors()).thenReturn(Collections.emptyList());
        when(builder.discoverInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultValues()).thenReturn(Collections.emptyMap());
        Object configSources = createConfigSources(builder);
        List<ConfigSource> sources = getSources(configSources);
        List<String> names = sources.stream().map(ConfigSource::getName).collect(Collectors.toList());
        List<String> expected = List.of("LocationSourceA", "LocationSourceB", "LocationFactorySource1", "LocationFactorySource2", "DefaultValuesConfigSource");
        assertEquals(expected, names, "All location‑based sources must be present and correctly ordered");
    }

    @Test
    void systemSourcesOnly() throws Exception {
        ConfigSource sysA = new SimpleConfigSource("SystemSourceA", 150, Map.of());
        ConfigSource sysB = new SimpleConfigSource("SystemSourceB", 250, Map.of());
        SmallRyeConfigBuilder builder = mock(SmallRyeConfigBuilder.class);
        when(builder.getSources()).thenReturn(Collections.emptyList());
        when(builder.getSourceProviders()).thenReturn(Collections.emptyList());
        when(builder.isAddDiscoveredSources()).thenReturn(false);
        when(builder.isAddDefaultSources()).thenReturn(false);
        when(builder.isAddSystemSources()).thenReturn(true);
        when(builder.isAddPropertiesSources()).thenReturn(false);
        when(builder.isAddDiscoveredInterceptors()).thenReturn(false);
        when(builder.isAddDefaultInterceptors()).thenReturn(false);
        when(builder.discoverSources()).thenReturn(Collections.emptyList());
        when(builder.getDefaultSources()).thenReturn(Collections.emptyList());
        when(builder.getSystemSources()).thenReturn(List.of(sysA, sysB));
        when(builder.getPropertiesSources()).thenReturn(Collections.emptyList());
        when(builder.getInterceptors()).thenReturn(Collections.emptyList());
        when(builder.discoverInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultValues()).thenReturn(Collections.emptyMap());
        Object configSources = createConfigSources(builder);
        List<String> names = getSources(configSources).stream().map(ConfigSource::getName).collect(Collectors.toList());
        List<String> expected = List.of("SystemSourceB", "SystemSourceA", "DefaultValuesConfigSource");
        assertEquals(expected, names);
    }

    @Test
    void propertiesSourcesOnly() throws Exception {
        ConfigSource propX = new SimpleConfigSource("PropertiesSourceX", 120, Map.of());
        ConfigSource propY = new SimpleConfigSource("PropertiesSourceY", 80, Map.of());
        SmallRyeConfigBuilder builder = mock(SmallRyeConfigBuilder.class);
        when(builder.getSources()).thenReturn(Collections.emptyList());
        when(builder.getSourceProviders()).thenReturn(Collections.emptyList());
        when(builder.isAddDiscoveredSources()).thenReturn(false);
        when(builder.isAddDefaultSources()).thenReturn(false);
        when(builder.isAddSystemSources()).thenReturn(false);
        when(builder.isAddPropertiesSources()).thenReturn(true);
        when(builder.isAddDiscoveredInterceptors()).thenReturn(false);
        when(builder.isAddDefaultInterceptors()).thenReturn(false);
        when(builder.discoverSources()).thenReturn(Collections.emptyList());
        when(builder.getDefaultSources()).thenReturn(Collections.emptyList());
        when(builder.getSystemSources()).thenReturn(Collections.emptyList());
        when(builder.getPropertiesSources()).thenReturn(List.of(propX, propY));
        when(builder.getInterceptors()).thenReturn(Collections.emptyList());
        when(builder.discoverInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultValues()).thenReturn(Collections.emptyMap());
        Object configSources = createConfigSources(builder);
        List<String> names = getSources(configSources).stream().map(ConfigSource::getName).collect(Collectors.toList());
        List<String> expected = List.of("PropertiesSourceX", "PropertiesSourceY", "DefaultValuesConfigSource");
        assertEquals(expected, names);
    }

    @Test
    void systemAndPropertiesCombined() throws Exception {
        ConfigSource sys = new SimpleConfigSource("SystemSource", 100, Map.of());
        ConfigSource prop = new SimpleConfigSource("PropertiesSource", 200, Map.of());
        SmallRyeConfigBuilder builder = mock(SmallRyeConfigBuilder.class);
        when(builder.getSources()).thenReturn(Collections.emptyList());
        when(builder.getSourceProviders()).thenReturn(Collections.emptyList());
        when(builder.isAddDiscoveredSources()).thenReturn(false);
        when(builder.isAddDefaultSources()).thenReturn(false);
        when(builder.isAddSystemSources()).thenReturn(true);
        when(builder.isAddPropertiesSources()).thenReturn(true);
        when(builder.isAddDiscoveredInterceptors()).thenReturn(false);
        when(builder.isAddDefaultInterceptors()).thenReturn(false);
        when(builder.discoverSources()).thenReturn(Collections.emptyList());
        when(builder.getDefaultSources()).thenReturn(Collections.emptyList());
        when(builder.getSystemSources()).thenReturn(List.of(sys));
        when(builder.getPropertiesSources()).thenReturn(List.of(prop));
        when(builder.getInterceptors()).thenReturn(Collections.emptyList());
        when(builder.discoverInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultValues()).thenReturn(Collections.emptyMap());
        Object configSources = createConfigSources(builder);
        List<String> names = getSources(configSources).stream().map(ConfigSource::getName).collect(Collectors.toList());
        List<String> expected = List.of("PropertiesSource", "SystemSource", "DefaultValuesConfigSource");
        assertEquals(expected, names);
    }

    @Test
    void sourceProviderSuppliesMultipleSources() throws Exception {
        ConfigSource prov1 = new SimpleConfigSource("ProviderSource1", 300, Map.of());
        ConfigSource prov2 = new SimpleConfigSource("ProviderSource2", 250, Map.of());
        ConfigSourceProvider provider = mock(ConfigSourceProvider.class);
        when(provider.getConfigSources(any(ClassLoader.class))).thenReturn(List.of(prov1, prov2));
        SmallRyeConfigBuilder builder = mock(SmallRyeConfigBuilder.class);
        when(builder.getSources()).thenReturn(Collections.emptyList());
        when(builder.getSourceProviders()).thenReturn(List.of(provider));
        when(builder.isAddDiscoveredSources()).thenReturn(false);
        when(builder.isAddDefaultSources()).thenReturn(false);
        when(builder.isAddSystemSources()).thenReturn(false);
        when(builder.isAddPropertiesSources()).thenReturn(false);
        when(builder.isAddDiscoveredInterceptors()).thenReturn(false);
        when(builder.isAddDefaultInterceptors()).thenReturn(false);
        when(builder.discoverSources()).thenReturn(Collections.emptyList());
        when(builder.getDefaultSources()).thenReturn(Collections.emptyList());
        when(builder.getSystemSources()).thenReturn(Collections.emptyList());
        when(builder.getPropertiesSources()).thenReturn(Collections.emptyList());
        when(builder.getInterceptors()).thenReturn(Collections.emptyList());
        when(builder.discoverInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultValues()).thenReturn(Collections.emptyMap());
        Object configSources = createConfigSources(builder);
        List<String> names = getSources(configSources).stream().map(ConfigSource::getName).collect(Collectors.toList());
        List<String> expected = List.of("ProviderSource1", "ProviderSource2", "DefaultValuesConfigSource");
        assertEquals(expected, names);
    }

    @Test
    void immutableConfigSourcesList() throws Exception {
        SmallRyeConfigBuilder builder = mock(SmallRyeConfigBuilder.class);
        when(builder.getSources()).thenReturn(Collections.emptyList());
        when(builder.getSourceProviders()).thenReturn(Collections.emptyList());
        when(builder.isAddDiscoveredSources()).thenReturn(false);
        when(builder.isAddDefaultSources()).thenReturn(false);
        when(builder.isAddSystemSources()).thenReturn(false);
        when(builder.isAddPropertiesSources()).thenReturn(false);
        when(builder.isAddDiscoveredInterceptors()).thenReturn(false);
        when(builder.isAddDefaultInterceptors()).thenReturn(false);
        when(builder.discoverSources()).thenReturn(Collections.emptyList());
        when(builder.getDefaultSources()).thenReturn(Collections.emptyList());
        when(builder.getSystemSources()).thenReturn(Collections.emptyList());
        when(builder.getPropertiesSources()).thenReturn(Collections.emptyList());
        when(builder.getInterceptors()).thenReturn(Collections.emptyList());
        when(builder.discoverInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultInterceptors()).thenReturn(Collections.emptyList());
        when(builder.getDefaultValues()).thenReturn(Collections.emptyMap());
        Object configSources = createConfigSources(builder);
        Iterable<ConfigSource> iterable = (Iterable<ConfigSource>) configSources.getClass().getDeclaredMethod("getSources").invoke(configSources);
        assertTrue(iterable instanceof Collection, "The iterable should also implement Collection");
        @SuppressWarnings("unchecked")
        Collection<ConfigSource> coll = (Collection<ConfigSource>) iterable;
        assertThrows(UnsupportedOperationException.class, () -> coll.add(new SimpleConfigSource("x", 0, Map.of())), "Adding to the returned collection must fail");
    }
}