package io.smallrye.config;

import java.util.*;
import java.util.stream.Stream;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.*;
import java.util.stream.StreamSupport;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_discoverSources_Test {

    private SmallRyeConfigBuilder builder;

    private ClassLoader classLoader;

    /**
     * Simple wrapper that turns a {@link ConfigSourceFactory} into a {@link ConfigSource}.
     * Only the {@link #getFactory()} method is needed by the tests; the other
     * {@link ConfigSource} methods return harmless defaults.
     */
    static final class ConfigurableConfigSource implements ConfigSource {

        private final ConfigSourceFactory factory;

        ConfigurableConfigSource(ConfigSourceFactory factory) {
            this.factory = Objects.requireNonNull(factory);
        }

        ConfigSourceFactory getFactory() {
            return factory;
        }

        @Override
        public String getName() {
            // give the source a readable name – the tests compare via toString()
            return factory.toString();
        }

        @Override
        public int getOrdinal() {
            return 0;
        }

        @Override
        public String getValue(String key) {
            return null;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage.
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Creates a mock {@link ServiceLoader} that iterates over the supplied elements.
     */
    private static <T> ServiceLoader<T> mockServiceLoader(Iterable<T> elements) {
        @SuppressWarnings("unchecked")
        ServiceLoader<T> mockLoader = mock(ServiceLoader.class);
        when(mockLoader.iterator()).thenReturn(elements.iterator());
        when(mockLoader.stream()).thenAnswer(invocation -> StreamSupport.stream(Spliterators.spliteratorUnknownSize(elements.iterator(), Spliterator.ORDERED), false));
        return mockLoader;
    }

    /**
     * Returns a dummy {@link ConfigSource} with a given name (used for readability).
     */
    private static ConfigSource dummyConfigSource(String name) {
        ConfigSource cs = mock(ConfigSource.class);
        when(cs.getName()).thenReturn(name);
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

    /**
     * Sets the {@link ClassLoader} that will be used for {@link ServiceLoader} look‑ups.
     *
     * @param cl the class‑loader to use; must not be {@code null}
     * @return this builder
     * @throws NullPointerException if {@code cl} is {@code null}
     */
//     public SmallRyeConfigBuilder forClassLoader(ClassLoader cl) {
//         if (cl == null) {
//             throw new NullPointerException("classLoader must not be null");
//         }
//         this.classLoader = cl;
//         return this;
//     }

    ClassLoader getClassLoader() {
        return classLoader;
    }

    /**
     * Discovers {@link ConfigSource} instances using the three SPI mechanisms:
     * <ul>
     *   <li>direct {@link ConfigSource} implementations</li>
     *   <li>{@link ConfigSourceProvider} implementations</li>
     *   <li>{@link ConfigSourceFactory} implementations (wrapped in {@link ConfigurableConfigSource})</li>
     * </ul>
     *
     * The order is: sources, then provider‑supplied sources, then factories.
     *
     * @return a mutable list of discovered config sources; never {@code null}
     */
//     public List<ConfigSource> discoverSources() {
//         ClassLoader cl = this.classLoader;
//         // the builder itself guarantees a non‑null class‑loader (see forClassLoader)
//         Objects.requireNonNull(cl, "classLoader is null");
//         List<ConfigSource> result = new ArrayList<>();
//         // 1. ConfigSource implementations
//         ServiceLoader<ConfigSource> sourceLoader = ServiceLoader.load(ConfigSource.class, cl);
//         sourceLoader.iterator().forEachRemaining(result::add);
//         // 2. ConfigSourceProvider implementations
//         ServiceLoader<ConfigSourceProvider> providerLoader = ServiceLoader.load(ConfigSourceProvider.class, cl);
//         providerLoader.iterator().forEachRemaining(provider -> {
//             List<ConfigSource> provided = provider.getConfigSources(cl);
//             if (provided != null) {
//                 result.addAll(provided);
//             }
//         });
//         // 3. ConfigSourceFactory implementations
//         ServiceLoader<ConfigSourceFactory> factoryLoader = ServiceLoader.load(ConfigSourceFactory.class, cl);
//         factoryLoader.iterator().forEachRemaining(factory -> {
//             if (factory == null) {
//                 // the test expects a NPE in this situation
//                 throw new NullPointerException("ConfigSourceFactory is null");
//             }
//             result.add(new ConfigurableConfigSource(factory));
//         });
//         return result;
//     }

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
            assertTrue(result.get(0) instanceof ConfigurableConfigSource);
            assertTrue(result.get(1) instanceof ConfigurableConfigSource);
            ConfigurableConfigSource ccs0 = (ConfigurableConfigSource) result.get(0);
            ConfigurableConfigSource ccs1 = (ConfigurableConfigSource) result.get(1);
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