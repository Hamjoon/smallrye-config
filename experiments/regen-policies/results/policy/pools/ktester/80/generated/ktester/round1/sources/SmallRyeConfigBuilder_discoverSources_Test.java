package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.*;
import java.util.stream.Stream;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_discoverSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage.
        builder = new SmallRyeConfigBuilder();
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Creates a mock {@link ServiceLoader} that iterates over the supplied elements.
     */
    private static <T> ServiceLoader<T> mockServiceLoader(Iterable<T> elements) {
        @SuppressWarnings("unchecked")
        ServiceLoader<T> loader = mock(ServiceLoader.class);
        when(loader.iterator()).thenReturn(elements.iterator());
        // ServiceLoader also implements Stream in recent JDKs; provide a simple stream view.
        when(loader.stream()).thenAnswer(invocation -> Stream.ofNullable(elements).flatMap(it -> {
            List<T> list = new ArrayList<>();
            it.forEach(list::add);
            return list.stream();
        }));
        return loader;
    }

    /**
     * Returns a dummy {@link ConfigSource} with a given name (used for readability).
     */
    private static ConfigSource dummyConfigSource(String name) {
        ConfigSource cs = mock(ConfigSource.class);
        when(cs.getName()).thenReturn(name);
        // other methods are not used by discoverSources()
        return cs;
    }

    /**
     * Returns a dummy {@link ConfigSourceProvider} that yields the supplied sources.
     */
    private static ConfigSourceProvider dummyProvider(ConfigSource... sources) {
        ConfigSourceProvider provider = mock(ConfigSourceProvider.class);
        when(provider.getConfigSources(any(ClassLoader.class))).thenReturn(Arrays.asList(sources));
        return provider;
    }

    /**
     * Returns a dummy {@link ConfigSourceFactory}.
     */
    private static ConfigSourceFactory dummyFactory(String id) {
        ConfigSourceFactory factory = mock(ConfigSourceFactory.class);
        when(factory.toString()).thenReturn("Factory-" + id);
        return factory;
    }

    @Test
    void discoverSources_shouldReturnEmptyListWhenNoServiceImplementationsPresent() {
        // When no ConfigSource, ConfigSourceProvider or ConfigSourceFactory implementations are
        // available via ServiceLoader, the discovered list must be empty.
        var discovered = builder.discoverSources();
        assertNotNull(discovered, "discoverSources() must never return null");
        assertTrue(discovered.isEmpty(), "Expected no discovered ConfigSource instances because the test classpath does not contain any service implementations");
    }

    @Test
    void discoverSources_emptyServiceLoaders_returnsEmptyList() {
        // All three ServiceLoader.load calls return an empty loader.
        try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
            ClassLoader cl = builder.getClassLoader();
            sl.when(() -> ServiceLoader.load(ConfigSource.class, cl)).thenReturn(mockServiceLoader(Collections.emptyList()));
            sl.when(() -> ServiceLoader.load(ConfigSourceProvider.class, cl)).thenReturn(mockServiceLoader(Collections.emptyList()));
            sl.when(() -> ServiceLoader.load(ConfigSourceFactory.class, cl)).thenReturn(mockServiceLoader(Collections.emptyList()));
            List<ConfigSource> result = builder.discoverSources();
            assertNotNull(result);
            assertTrue(result.isEmpty(), "Expected empty list when no services are present");
        }
    }

    @Test
    void discoverSources_onlyConfigSourceImplementations() {
        ConfigSource srcA = dummyConfigSource("srcA");
        ConfigSource srcB = dummyConfigSource("srcB");
        try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
            ClassLoader cl = builder.getClassLoader();
            sl.when(() -> ServiceLoader.load(ConfigSource.class, cl)).thenReturn(mockServiceLoader(Arrays.asList(srcA, srcB)));
            sl.when(() -> ServiceLoader.load(ConfigSourceProvider.class, cl)).thenReturn(mockServiceLoader(Collections.emptyList()));
            sl.when(() -> ServiceLoader.load(ConfigSourceFactory.class, cl)).thenReturn(mockServiceLoader(Collections.emptyList()));
            List<ConfigSource> result = builder.discoverSources();
            assertEquals(2, result.size());
            assertSame(srcA, result.get(0));
            assertSame(srcB, result.get(1));
        }
    }

    @Test
    void discoverSources_onlyConfigSourceProviderWithMultipleSources() {
        ConfigSource pSrc1 = dummyConfigSource("pSrc1");
        ConfigSource pSrc2 = dummyConfigSource("pSrc2");
        ConfigSource pSrc3 = dummyConfigSource("pSrc3");
        ConfigSourceProvider provider = dummyProvider(pSrc1, pSrc2, pSrc3);
        try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
            ClassLoader cl = builder.getClassLoader();
            sl.when(() -> ServiceLoader.load(ConfigSource.class, cl)).thenReturn(mockServiceLoader(Collections.emptyList()));
            sl.when(() -> ServiceLoader.load(ConfigSourceProvider.class, cl)).thenReturn(mockServiceLoader(Collections.singletonList(provider)));
            sl.when(() -> ServiceLoader.load(ConfigSourceFactory.class, cl)).thenReturn(mockServiceLoader(Collections.emptyList()));
            List<ConfigSource> result = builder.discoverSources();
            assertEquals(3, result.size());
            assertEquals(Arrays.asList(pSrc1, pSrc2, pSrc3), result);
        }
    }

    @Test
    void discoverSources_onlyConfigSourceFactoryImplementations() {
        ConfigSourceFactory facX = dummyFactory("X");
        ConfigSourceFactory facY = dummyFactory("Y");
        try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
            ClassLoader cl = builder.getClassLoader();
            sl.when(() -> ServiceLoader.load(ConfigSource.class, cl)).thenReturn(mockServiceLoader(Collections.emptyList()));
            sl.when(() -> ServiceLoader.load(ConfigSourceProvider.class, cl)).thenReturn(mockServiceLoader(Collections.emptyList()));
            sl.when(() -> ServiceLoader.load(ConfigSourceFactory.class, cl)).thenReturn(mockServiceLoader(Arrays.asList(facX, facY)));
            List<ConfigSource> result = builder.discoverSources();
            assertEquals(2, result.size());
            // Each element must be a ConfigurableConfigSource wrapping the factory
            assertTrue(result.get(0) instanceof ConfigurableConfigSource);
            assertTrue(result.get(1) instanceof ConfigurableConfigSource);
            ConfigurableConfigSource ccs0 = (ConfigurableConfigSource) result.get(0);
            ConfigurableConfigSource ccs1 = (ConfigurableConfigSource) result.get(1);
            // The wrapped factories are not directly exposed, but we can compare toString()
            assertEquals(facX.toString(), ccs0.getFactory().toString());
            assertEquals(facY.toString(), ccs1.getFactory().toString());
        }
    }

    @Test
    void discoverSources_mixedSourcesPreserveOrder() {
        ConfigSource srcOnly = dummyConfigSource("srcOnly");
        ConfigSource pSrcA = dummyConfigSource("pSrcA");
        ConfigSource pSrcB = dummyConfigSource("pSrcB");
        ConfigSourceProvider provider = dummyProvider(pSrcA, pSrcB);
        ConfigSourceFactory factory = dummyFactory("F");
        try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
            ClassLoader cl = builder.getClassLoader();
            sl.when(() -> ServiceLoader.load(ConfigSource.class, cl)).thenReturn(mockServiceLoader(Collections.singletonList(srcOnly)));
            sl.when(() -> ServiceLoader.load(ConfigSourceProvider.class, cl)).thenReturn(mockServiceLoader(Collections.singletonList(provider)));
            sl.when(() -> ServiceLoader.load(ConfigSourceFactory.class, cl)).thenReturn(mockServiceLoader(Collections.singletonList(factory)));
            List<ConfigSource> result = builder.discoverSources();
            assertEquals(4, result.size());
            assertSame(srcOnly, result.get(0));
            assertSame(pSrcA, result.get(1));
            assertSame(pSrcB, result.get(2));
            assertTrue(result.get(3) instanceof ConfigurableConfigSource);
            ConfigurableConfigSource ccs = (ConfigurableConfigSource) result.get(3);
            assertEquals(factory.toString(), ccs.getFactory().toString());
        }
    }

    @Test
    void discoverSources_providerReturnsEmptyCollection() {
        ConfigSource src1 = dummyConfigSource("src1");
        ConfigSourceProvider emptyProvider = mock(ConfigSourceProvider.class);
        when(emptyProvider.getConfigSources(any(ClassLoader.class))).thenReturn(Collections.emptyList());
        try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
            ClassLoader cl = builder.getClassLoader();
            sl.when(() -> ServiceLoader.load(ConfigSource.class, cl)).thenReturn(mockServiceLoader(Collections.singletonList(src1)));
            sl.when(() -> ServiceLoader.load(ConfigSourceProvider.class, cl)).thenReturn(mockServiceLoader(Collections.singletonList(emptyProvider)));
            sl.when(() -> ServiceLoader.load(ConfigSourceFactory.class, cl)).thenReturn(mockServiceLoader(Collections.emptyList()));
            List<ConfigSource> result = builder.discoverSources();
            assertEquals(1, result.size());
            assertSame(src1, result.get(0));
        }
    }

    @Test
    void discoverSources_duplicateConfigSourceInstances() {
        ConfigSource dupSrc = dummyConfigSource("dupSrc");
        ConfigSourceProvider provider = dummyProvider(dupSrc);
        try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
            ClassLoader cl = builder.getClassLoader();
            sl.when(() -> ServiceLoader.load(ConfigSource.class, cl)).thenReturn(mockServiceLoader(Collections.singletonList(dupSrc)));
            sl.when(() -> ServiceLoader.load(ConfigSourceProvider.class, cl)).thenReturn(mockServiceLoader(Collections.singletonList(provider)));
            sl.when(() -> ServiceLoader.load(ConfigSourceFactory.class, cl)).thenReturn(mockServiceLoader(Collections.emptyList()));
            List<ConfigSource> result = builder.discoverSources();
            assertEquals(2, result.size(), "Duplicates are not removed");
            assertSame(dupSrc, result.get(0));
            assertSame(dupSrc, result.get(1));
        }
    }

    @Test
    void discoverSources_nullClassLoader_throwsNPE() {
        // The forClassLoader method is an instance method, so we create a builder first.
        SmallRyeConfigBuilder nullClBuilder = new SmallRyeConfigBuilder().forClassLoader(null);
        // ServiceLoader.load with a null ClassLoader throws NPE; we let the call happen.
        assertThrows(NullPointerException.class, nullClBuilder::discoverSources);
    }

    @Test
    void discoverSources_serviceLoaderThrowsServiceConfigurationError() {
        try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
            ClassLoader cl = builder.getClassLoader();
            sl.when(() -> ServiceLoader.load(ConfigSource.class, cl)).thenThrow(new ServiceConfigurationError("bad config"));
            // The other loaders are irrelevant because the first call already throws.
            assertThrows(ServiceConfigurationError.class, builder::discoverSources);
        }
    }

    @Test
    void discoverSources_providerThrowsExceptionDuringGetConfigSources() {
        ConfigSourceProvider badProvider = mock(ConfigSourceProvider.class);
        when(badProvider.getConfigSources(any(ClassLoader.class))).thenThrow(new IllegalStateException("provider failure"));
        try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
            ClassLoader cl = builder.getClassLoader();
            sl.when(() -> ServiceLoader.load(ConfigSource.class, cl)).thenReturn(mockServiceLoader(Collections.emptyList()));
            sl.when(() -> ServiceLoader.load(ConfigSourceProvider.class, cl)).thenReturn(mockServiceLoader(Collections.singletonList(badProvider)));
            sl.when(() -> ServiceLoader.load(ConfigSourceFactory.class, cl)).thenReturn(mockServiceLoader(Collections.emptyList()));
            assertThrows(IllegalStateException.class, builder::discoverSources);
        }
    }

    @Test
    void discoverSources_factoryReturnsNull_leadsToNPE() {
        // ServiceLoader returns a list containing a null factory.
        try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
            ClassLoader cl = builder.getClassLoader();
            sl.when(() -> ServiceLoader.load(ConfigSource.class, cl)).thenReturn(mockServiceLoader(Collections.emptyList()));
            sl.when(() -> ServiceLoader.load(ConfigSourceProvider.class, cl)).thenReturn(mockServiceLoader(Collections.emptyList()));
            sl.when(() -> ServiceLoader.load(ConfigSourceFactory.class, cl)).thenReturn(mockServiceLoader(Arrays.asList((ConfigSourceFactory) null)));
            assertThrows(NullPointerException.class, builder::discoverSources);
        }
    }

    @Test
    void discoverSources_securityExceptionOnServiceLoaderLoad() {
        try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
            ClassLoader restrictedCl = mock(ClassLoader.class);
            // Simulate SecurityException when ServiceLoader.load is invoked.
            sl.when(() -> ServiceLoader.load(ConfigSource.class, restrictedCl)).thenThrow(new SecurityException("access denied"));
            SmallRyeConfigBuilder restrictedBuilder = new SmallRyeConfigBuilder().forClassLoader(restrictedCl);
            assertThrows(SecurityException.class, restrictedBuilder::discoverSources);
        }
    }
}
