package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.mockito.ArgumentCaptor;
// <-- added
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_discoverSources_Test {

    private SmallRyeConfigBuilder builder;

    private MockedStatic<ServiceLoader> serviceLoaderMock;

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
        // Mock the static ServiceLoader methods for the duration of each test.
        serviceLoaderMock = Mockito.mockStatic(ServiceLoader.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock so that other tests are not affected.
        serviceLoaderMock.close();
    }

    /* -------------------------------------------------
     * Helper – creates a ServiceLoader mock that returns the given instances.
     * ------------------------------------------------- */
    private <T> ServiceLoader<T> mockLoaderWith(List<T> instances) {
        // Use a Mockito mock for ServiceLoader; override iterator() to return the supplied list.
        ServiceLoader<T> loader = mock(ServiceLoader.class);
        when(loader.iterator()).thenReturn(instances.iterator());
        return loader;
    }

    /**
     * Verify that {@code discoverSources()} aggregates:
     * <ol>
     *   <li>ConfigSource instances discovered directly via ServiceLoader</li>
     *   <li>ConfigSources returned by ConfigSourceProvider instances</li>
     *   <li>ConfigurableConfigSource wrappers created from ConfigSourceFactory instances</li>
     * </ol>
     */
    @Test
    void testDiscoverSourcesAggregatesAllKinds() {
        /* -------------------------------------------------
         * Arrange – create mocks for the three service types
         * ------------------------------------------------- */
        // 1. ConfigSource instances
        ConfigSource csA = mock(ConfigSource.class);
        ConfigSource csB = mock(ConfigSource.class);
        ServiceLoader<ConfigSource> csLoader = mock(ServiceLoader.class);
        when(csLoader.iterator()).thenReturn(Arrays.asList(csA, csB).iterator());
        // 2. ConfigSourceProvider returning a single ConfigSource
        ConfigSource csFromProvider = mock(ConfigSource.class);
        ConfigSourceProvider provider = mock(ConfigSourceProvider.class);
        when(provider.getConfigSources(any(ClassLoader.class))).thenReturn(Collections.singletonList(csFromProvider));
        ServiceLoader<ConfigSourceProvider> providerLoader = mock(ServiceLoader.class);
        when(providerLoader.iterator()).thenReturn(Collections.singleton(provider).iterator());
        // 3. ConfigSourceFactory – the builder wraps it into a ConfigurableConfigSource
        ConfigSourceFactory factory = mock(ConfigSourceFactory.class);
        ServiceLoader<ConfigSourceFactory> factoryLoader = mock(ServiceLoader.class);
        when(factoryLoader.iterator()).thenReturn(Collections.singleton(factory).iterator());
        // -----------------------------------------------------------------
        // Stub the static ServiceLoader.load(...) calls to return our mocks
        // -----------------------------------------------------------------
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSource.class), any(ClassLoader.class))).thenReturn(csLoader);
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any(ClassLoader.class))).thenReturn(providerLoader);
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any(ClassLoader.class))).thenReturn(factoryLoader);
        /* -----------------
         * Act
         * ----------------- */
        List<ConfigSource> discovered = builder.discoverSources();
        /* -----------------
         * Assert
         * ----------------- */
        // we expect 2 (direct) + 1 (provider) + 1 (factory wrapper) = 4 entries
        assertEquals(4, discovered.size(), "discoverSources() should return a list containing all discovered ConfigSources");
        // direct ConfigSources must be present
        assertTrue(discovered.contains(csA), "Direct ConfigSource A should be present");
        assertTrue(discovered.contains(csB), "Direct ConfigSource B should be present");
        // provider‑generated ConfigSource must be present
        assertTrue(discovered.contains(csFromProvider), "ConfigSource returned by a ConfigSourceProvider should be present");
        // the factory result is wrapped in a ConfigurableConfigSource – we cannot refer to the class
        // directly (it is package‑private), but we can check the runtime type name.
        boolean hasFactoryWrapper = discovered.stream().anyMatch(cs -> cs.getClass().getSimpleName().equals("ConfigurableConfigSource"));
        assertTrue(hasFactoryWrapper, "A ConfigurableConfigSource (wrapper for ConfigSourceFactory) should be present");
    }

    /**
     * Verify that an empty discovery (no services) yields an empty list.
     */
    @Test
    void testDiscoverSourcesWhenNoServices() {
        // All ServiceLoaders return empty iterators
        ServiceLoader<ConfigSource> emptyCsLoader = mock(ServiceLoader.class);
        when(emptyCsLoader.iterator()).thenReturn(Collections.emptyIterator());
        ServiceLoader<ConfigSourceProvider> emptyProviderLoader = mock(ServiceLoader.class);
        when(emptyProviderLoader.iterator()).thenReturn(Collections.emptyIterator());
        ServiceLoader<ConfigSourceFactory> emptyFactoryLoader = mock(ServiceLoader.class);
        when(emptyFactoryLoader.iterator()).thenReturn(Collections.emptyIterator());
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSource.class), any(ClassLoader.class))).thenReturn(emptyCsLoader);
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any(ClassLoader.class))).thenReturn(emptyProviderLoader);
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any(ClassLoader.class))).thenReturn(emptyFactoryLoader);
        List<ConfigSource> discovered = builder.discoverSources();
        assertTrue(discovered.isEmpty(), "When no ConfigSource, ConfigSourceProvider or ConfigSourceFactory services are present, discoverSources() should return an empty list");
    }

    /* -------------------------------------------------
     * 2. ConfigSource Services
     * ------------------------------------------------- */
    @Test
    void testDiscoverSources_SingleConfigSource() {
        ConfigSource cs = mock(ConfigSource.class);
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSource.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.singletonList(cs)));
        // other loaders empty
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        List<ConfigSource> result = builder.discoverSources();
        assertEquals(1, result.size(), "Exactly one ConfigSource should be returned");
        assertSame(cs, result.get(0), "The returned ConfigSource must be the one discovered via ServiceLoader");
    }

    @Test
    void testDiscoverSources_MultipleConfigSourcesPreserveOrder() {
        ConfigSource cs1 = mock(ConfigSource.class);
        ConfigSource cs2 = mock(ConfigSource.class);
        ConfigSource cs3 = mock(ConfigSource.class);
        List<ConfigSource> sources = Arrays.asList(cs1, cs2, cs3);
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSource.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(sources));
        // other loaders empty
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        List<ConfigSource> result = builder.discoverSources();
        assertEquals(3, result.size(), "Three ConfigSources should be returned");
        assertIterableEquals(sources, result, "The order of ConfigSources must be the same as ServiceLoader iteration order");
    }

    /* -------------------------------------------------
     * 3. ConfigSourceProvider Services
     * ------------------------------------------------- */
    @Test
    void testDiscoverSources_SingleProviderTwoSources() {
        ConfigSource p1 = mock(ConfigSource.class);
        ConfigSource p2 = mock(ConfigSource.class);
        ConfigSourceProvider provider = mock(ConfigSourceProvider.class);
        when(provider.getConfigSources(any(ClassLoader.class))).thenReturn(Arrays.asList(p1, p2));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSource.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.singletonList(provider)));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        List<ConfigSource> result = builder.discoverSources();
        assertEquals(2, result.size(), "Two ConfigSources should be returned from the provider");
        assertTrue(result.containsAll(Arrays.asList(p1, p2)), "Both provider‑returned sources must be present");
    }

    @Test
    void testDiscoverSources_TwoProvidersFourSources() {
        // Provider 1 returns two sources
        ConfigSource p1a = mock(ConfigSource.class);
        ConfigSource p1b = mock(ConfigSource.class);
        ConfigSourceProvider provider1 = mock(ConfigSourceProvider.class);
        when(provider1.getConfigSources(any(ClassLoader.class))).thenReturn(Arrays.asList(p1a, p1b));
        // Provider 2 returns two sources
        ConfigSource p2a = mock(ConfigSource.class);
        ConfigSource p2b = mock(ConfigSource.class);
        ConfigSourceProvider provider2 = mock(ConfigSourceProvider.class);
        when(provider2.getConfigSources(any(ClassLoader.class))).thenReturn(Arrays.asList(p2a, p2b));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSource.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Arrays.asList(provider1, provider2)));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        List<ConfigSource> result = builder.discoverSources();
        assertEquals(4, result.size(), "Four ConfigSources should be aggregated from two providers");
        assertTrue(result.subList(0, 2).containsAll(Arrays.asList(p1a, p1b)), "First two entries must come from provider‑1");
        assertTrue(result.subList(2, 4).containsAll(Arrays.asList(p2a, p2b)), "Last two entries must come from provider‑2");
    }

    /* -------------------------------------------------
     * 4. ConfigSourceFactory Services
     * ------------------------------------------------- */
    @Test
    void testDiscoverSources_SingleFactoryWrapped() {
        ConfigSourceFactory factory = mock(ConfigSourceFactory.class);
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSource.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.singletonList(factory)));
        List<ConfigSource> result = builder.discoverSources();
        assertEquals(1, result.size(), "One wrapper should be added for the single factory");
        ConfigSource wrapper = result.get(0);
        assertEquals("ConfigurableConfigSource", wrapper.getClass().getSimpleName(), "The wrapper must be an instance of ConfigurableConfigSource");
    }

    @Test
    void testDiscoverSources_MultipleFactoriesWrapped() {
        ConfigSourceFactory f1 = mock(ConfigSourceFactory.class);
        ConfigSourceFactory f2 = mock(ConfigSourceFactory.class);
        ConfigSourceFactory f3 = mock(ConfigSourceFactory.class);
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSource.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Arrays.asList(f1, f2, f3)));
        List<ConfigSource> result = builder.discoverSources();
        assertEquals(3, result.size(), "Three wrappers must be added for three factories");
        for (ConfigSource cs : result) {
            assertEquals("ConfigurableConfigSource", cs.getClass().getSimpleName(), "Each entry must be a ConfigurableConfigSource wrapper");
        }
    }

    /* -------------------------------------------------
     * 5. Combined Services – order verification
     * ------------------------------------------------- */
    @Test
    void testDiscoverSources_CombinedOrder() {
        // Direct ConfigSources (2)
        ConfigSource d1 = mock(ConfigSource.class);
        ConfigSource d2 = mock(ConfigSource.class);
        ServiceLoader<ConfigSource> csLoader = mockLoaderWith(Arrays.asList(d1, d2));
        // Provider 1 (2 sources)
        ConfigSource p1a = mock(ConfigSource.class);
        ConfigSource p1b = mock(ConfigSource.class);
        ConfigSourceProvider provider1 = mock(ConfigSourceProvider.class);
        when(provider1.getConfigSources(any(ClassLoader.class))).thenReturn(Arrays.asList(p1a, p1b));
        // Provider 2 (1 source)
        ConfigSource p2a = mock(ConfigSource.class);
        ConfigSourceProvider provider2 = mock(ConfigSourceProvider.class);
        when(provider2.getConfigSources(any(ClassLoader.class))).thenReturn(Collections.singletonList(p2a));
        ServiceLoader<ConfigSourceProvider> providerLoader = mockLoaderWith(Arrays.asList(provider1, provider2));
        // Factories (2)
        ConfigSourceFactory f1 = mock(ConfigSourceFactory.class);
        ConfigSourceFactory f2 = mock(ConfigSourceFactory.class);
        ServiceLoader<ConfigSourceFactory> factoryLoader = mockLoaderWith(Arrays.asList(f1, f2));
        // Stub static loads
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSource.class), any(ClassLoader.class))).thenReturn(csLoader);
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any(ClassLoader.class))).thenReturn(providerLoader);
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any(ClassLoader.class))).thenReturn(factoryLoader);
        List<ConfigSource> result = builder.discoverSources();
        assertEquals(7, result.size(), "Combined scenario must yield 7 entries");
        // Expected order:
        // 0-1: direct ConfigSources
        // 2-4: provider‑1 (2) + provider‑2 (1) in discovery order
        // 5-6: factory wrappers
        assertSame(d1, result.get(0));
        assertSame(d2, result.get(1));
        assertTrue(result.subList(2, 5).containsAll(Arrays.asList(p1a, p1b, p2a)));
        assertTrue(result.subList(5, 7).stream().allMatch(cs -> cs.getClass().getSimpleName().equals("ConfigurableConfigSource")), "Last two entries must be ConfigurableConfigSource wrappers");
    }

    /* -------------------------------------------------
     * 6. Provider returns empty collection
     * ------------------------------------------------- */
    @Test
    void testDiscoverSources_ProviderReturnsEmptyCollection() {
        ConfigSource direct = mock(ConfigSource.class);
        ConfigSourceProvider emptyProvider = mock(ConfigSourceProvider.class);
        when(emptyProvider.getConfigSources(any(ClassLoader.class))).thenReturn(Collections.emptyList());
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSource.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.singletonList(direct)));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.singletonList(emptyProvider)));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        List<ConfigSource> result = builder.discoverSources();
        assertEquals(1, result.size(), "Only the direct ConfigSource should be present");
        assertSame(direct, result.get(0));
    }

    /* -------------------------------------------------
     * 7. Provider returns collection containing null
     * ------------------------------------------------- */
    @Test
    void testDiscoverSources_ProviderReturnsNullElement() {
        ConfigSource direct = mock(ConfigSource.class);
        ConfigSource valid = mock(ConfigSource.class);
        ConfigSourceProvider provider = mock(ConfigSourceProvider.class);
        when(provider.getConfigSources(any(ClassLoader.class))).thenReturn(Arrays.asList(valid, null));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSource.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.singletonList(direct)));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.singletonList(provider)));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        List<ConfigSource> result = builder.discoverSources();
        assertEquals(3, result.size(), "List size must reflect the null entry");
        assertSame(direct, result.get(0));
        assertSame(valid, result.get(1));
        assertNull(result.get(2), "The third element should be null as supplied by the provider");
    }

    /* -------------------------------------------------
     * 8. Duplicate ConfigSource instances (direct + provider)
     * ------------------------------------------------- */
    @Test
    void testDiscoverSources_DuplicateInstancesNotDeduped() {
        ConfigSource shared = mock(ConfigSource.class);
        ConfigSourceProvider provider = mock(ConfigSourceProvider.class);
        when(provider.getConfigSources(any(ClassLoader.class))).thenReturn(Collections.singletonList(shared));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSource.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.singletonList(shared)));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.singletonList(provider)));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        List<ConfigSource> result = builder.discoverSources();
        assertEquals(2, result.size(), "Both occurrences should be present");
        assertSame(shared, result.get(0));
        assertSame(shared, result.get(1), "The same instance appears twice");
    }

    /* -------------------------------------------------
     * 9. Custom ClassLoader isolation
     * ------------------------------------------------- */
    @Test
    void testDiscoverSources_UsesCustomClassLoader() {
        ClassLoader custom = mock(ClassLoader.class);
        builder.forClassLoader(custom);
        ConfigSource cs = mock(ConfigSource.class);
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSource.class), eq(custom))).thenReturn(mockLoaderWith(Collections.singletonList(cs)));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), eq(custom))).thenReturn(mockLoaderWith(Collections.emptyList()));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), eq(custom))).thenReturn(mockLoaderWith(Collections.emptyList()));
        List<ConfigSource> result = builder.discoverSources();
        assertEquals(1, result.size());
        assertSame(cs, result.get(0));
    }

    /* -------------------------------------------------
     * 10. ServiceLoader failures – ConfigSource
     * ------------------------------------------------- */
    @Test
    void testDiscoverSources_ServiceLoaderConfigSourceFailure() {
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSource.class), any(ClassLoader.class))).thenThrow(new ServiceConfigurationError("bad config source"));
        ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, () -> builder.discoverSources(), "ServiceConfigurationError from ConfigSource ServiceLoader must propagate");
        assertEquals("bad config source", thrown.getMessage());
    }

    /* -------------------------------------------------
     * 11. ServiceLoader failures – ConfigSourceProvider
     * ------------------------------------------------- */
    @Test
    void testDiscoverSources_ServiceLoaderProviderFailure() {
        // ConfigSource loader works (empty)
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSource.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        // Provider loader throws
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any(ClassLoader.class))).thenThrow(new ServiceConfigurationError("bad provider"));
        ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, () -> builder.discoverSources(), "ServiceConfigurationError from ConfigSourceProvider ServiceLoader must propagate");
        assertEquals("bad provider", thrown.getMessage());
    }

    /* -------------------------------------------------
     * 12. ServiceLoader failures – ConfigSourceFactory
     * ------------------------------------------------- */
    @Test
    void testDiscoverSources_ServiceLoaderFactoryFailure() {
        // ConfigSource and Provider loaders empty
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSource.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        // Factory loader throws
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any(ClassLoader.class))).thenThrow(new ServiceConfigurationError("bad factory"));
        ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, () -> builder.discoverSources(), "ServiceConfigurationError from ConfigSourceFactory ServiceLoader must propagate");
        assertEquals("bad factory", thrown.getMessage());
    }

    /* -------------------------------------------------
     * 13. Provider throws exception during getConfigSources()
     * ------------------------------------------------- */
    @Test
    void testDiscoverSources_ProviderThrowsException() {
        ConfigSourceProvider badProvider = mock(ConfigSourceProvider.class);
        when(badProvider.getConfigSources(any(ClassLoader.class))).thenThrow(new IllegalStateException("provider failure"));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSource.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.singletonList(badProvider)));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> builder.discoverSources(), "Exception from provider.getConfigSources must propagate");
        assertEquals("provider failure", thrown.getMessage());
    }

    /* -------------------------------------------------
     * 14. Provider returns null collection (NPE)
     * ------------------------------------------------- */
    @Test
    void testDiscoverSources_ProviderReturnsNullCollection() {
        ConfigSourceProvider nullProvider = mock(ConfigSourceProvider.class);
        when(nullProvider.getConfigSources(any(ClassLoader.class))).thenReturn(null);
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSource.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.singletonList(nullProvider)));
        serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any(ClassLoader.class))).thenReturn(mockLoaderWith(Collections.emptyList()));
        assertThrows(NullPointerException.class, () -> builder.discoverSources(), "Iterating over a null collection from a provider must cause NPE");
    }

    /* -------------------------------------------------
     * 15. Null ClassLoader on builder
     * ------------------------------------------------- */
    @Test
    void testDiscoverSources_NullClassLoader() {
        // set internal classLoader to null
        builder.forClassLoader(null);
        // The static mock will be invoked with a null argument; we let the real ServiceLoader
        // throw NPE by not stubbing this particular call.
        assertThrows(NullPointerException.class, () -> builder.discoverSources(), "ServiceLoader.load with a null ClassLoader should throw NPE");
    }
}
