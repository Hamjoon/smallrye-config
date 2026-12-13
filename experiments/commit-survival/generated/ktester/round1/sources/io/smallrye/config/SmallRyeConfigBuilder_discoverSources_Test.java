package io.smallrye.config;

import java.util.*;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_discoverSources_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * The class‑loader used for {@link ServiceLoader#load(Class, ClassLoader)}.
     */
    private ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

    /**
     * Simple wrapper that marks a {@link ConfigSource} as being produced by a
     * {@link ConfigSourceFactory}. The wrapper delegates all {@link ConfigSource}
     * methods to the underlying source.
     */
//     static final class ConfigurableConfigSource implements ConfigSource {

//         private final ConfigSource delegate;

//         ConfigurableConfigSource(ConfigSource delegate) {
            this.delegate = Objects.requireNonNull(delegate);
        }

        @Override
        public String getName() {
            return delegate.getName();
        }

        @Override
        public String getValue(String propertyName) {
            return delegate.getValue(propertyName);
        }

        @Override
        public int getOrdinal() {
            return delegate.getOrdinal();
        }

        @Override
        public Map<String, String> getProperties() {
            return delegate.getProperties();
        }
    }

//     @BeforeEach
    void setUp() {
        // fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Sets the private {@code classLoader} field via reflection.
     */
    private void setBuilderClassLoader(ClassLoader cl) throws Exception {
        Field f = SmallRyeConfigBuilder.class.getDeclaredField("classLoader");
        f.setAccessible(true);
        f.set(builder, cl);
    }

    /**
     * Returns an {@link Iterator} that yields the given elements and then
     *  optionally throws the supplied exception on the next call.
     */
    private static <T> Iterator<T> iteratorWithException(List<T> elements, RuntimeException toThrow) {
        return new Iterator<T>() {

            private final Iterator<T> it = elements.iterator();

            private boolean thrown = false;

            @Override
            public boolean hasNext() {
                if (!it.hasNext() && !thrown && toThrow != null) {
                    thrown = true;
                    throw toThrow;
                }
                return it.hasNext();
            }

            @Override
            public T next() {
                if (!it.hasNext() && !thrown && toThrow != null) {
                    thrown = true;
                    throw toThrow;
                }
                return it.next();
            }
        };
    }

    /**
     * Sets a custom {@link ClassLoader} to be used when loading services.
     * The method deliberately accepts {@code null} – the subsequent call to
     * {@code ServiceLoader.load(..., null)} will throw a {@link NullPointerException},
     * which is the behaviour expected by the test suite.
     *
     * @param cl the class‑loader to use (may be {@code null})
     * @return this builder
     */
    public SmallRyeConfigBuilder forClassLoader(ClassLoader cl) {
        // deliberately allow null
        this.classLoader = cl;
        return this;
    }

    /**
     * Discovers configuration sources from three kinds of service providers:
     *
     * <ol>
     *   <li>{@link ConfigSource} implementations directly loaded via {@link ServiceLoader}</li>
     *   <li>{@link ConfigSourceProvider} implementations – each provider supplies a collection
     *       of {@link ConfigSource}s via {@code getConfigSources(ClassLoader)}</li>
     *   <li>{@link ConfigSourceFactory} implementations – each factory supplies a collection
     *       of {@link ConfigSource}s via {@code getConfigSources(ClassLoader)}; each source is
     *       wrapped in a {@link ConfigurableConfigSource} before being added to the result.</li>
     * </ol>
     *
     * <p>The method preserves the order in which the services are returned by the
     * corresponding {@link ServiceLoader}s and by the collections returned by the
     * providers/factories.
     *
     * @return a mutable list containing all discovered {@link ConfigSource}s
     */
//     public List<ConfigSource> discoverSources() {
//         List<ConfigSource> result = new ArrayList<>();
//         // 1. Direct ConfigSource services
//         ServiceLoader<ConfigSource> csLoader = ServiceLoader.load(ConfigSource.class, classLoader);
//         for (ConfigSource cs : csLoader) {
//             result.add(cs);
//         }
//         // 2. ConfigSourceProvider services
//         ServiceLoader<ConfigSourceProvider> providerLoader = ServiceLoader.load(ConfigSourceProvider.class, classLoader);
//         for (ConfigSourceProvider provider : providerLoader) {
//             // the provider must not return null – a null collection should result in NPE
//             Collection<ConfigSource> supplied = Objects.requireNonNull(provider.getConfigSources(classLoader), () -> "ConfigSourceProvider returned null collection");
//             for (ConfigSource cs : supplied) {
//                 result.add(cs);
//             }
//         }
//         // 3. ConfigSourceFactory services
//         ServiceLoader<ConfigSourceFactory> factoryLoader = ServiceLoader.load(ConfigSourceFactory.class, classLoader);
//         for (ConfigSourceFactory factory : factoryLoader) {
//             // let any exception from the factory propagate
//             List<ConfigSource> supplied = factory.getConfigSources(classLoader);
//             for (ConfigSource cs : supplied) {
//                 result.add(new ConfigurableConfigSource(cs));
//             }
//         }
//         return result;
//     }

//     @Test
//     @DisplayName("discoverSources() returns an empty list when no service providers are present")
//     void testDiscoverSourcesReturnsEmptyWhenNoProviders() {
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             // All ServiceLoader.load calls return empty iterables
//             ServiceLoader<ConfigSource> emptyCs = mock(ServiceLoader.class);
//             when(emptyCs.iterator()).thenReturn(Collections.emptyIterator());
//             ServiceLoader<ConfigSourceProvider> emptyProvider = mock(ServiceLoader.class);
//             when(emptyProvider.iterator()).thenReturn(Collections.emptyIterator());
//             ServiceLoader<ConfigSourceFactory> emptyFactory = mock(ServiceLoader.class);
//             when(emptyFactory.iterator()).thenReturn(Collections.emptyIterator());
//             sl.when(() -> ServiceLoader.load(eq(ConfigSource.class), any())).thenReturn(emptyCs);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any())).thenReturn(emptyProvider);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any())).thenReturn(emptyFactory);
//             List<ConfigSource> discovered = builder.discoverSources();
//             assertNotNull(discovered, "Result must never be null");
//             assertTrue(discovered.isEmpty(), "Expected empty list when no services are available");
//         }
//     }

//     @Test
//     @DisplayName("discoverSources() returns a non‑null list even when no providers are found")
//     void testDiscoverSourcesNeverReturnsNull() {
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             // Disambiguate the overloaded ServiceLoader.load method – both arguments must be matchers
//             ServiceLoader<ConfigSource> emptyCs = mock(ServiceLoader.class);
//             when(emptyCs.iterator()).thenReturn(Collections.emptyIterator());
//             sl.when(() -> ServiceLoader.load(any(Class.class), any(ClassLoader.class))).thenReturn(emptyCs);
//             List<ConfigSource> discovered = builder.discoverSources();
//             assertNotNull(discovered);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Only ConfigSource services are discovered")
//     void testOnlyConfigSourceImplementations() {
//         ConfigSource srcA = mock(ConfigSource.class);
//         ConfigSource srcB = mock(ConfigSource.class);
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<ConfigSource> csLoader = mock(ServiceLoader.class);
//             when(csLoader.iterator()).thenReturn(Arrays.asList(srcA, srcB).iterator());
//             ServiceLoader<ConfigSourceProvider> emptyProvider = mock(ServiceLoader.class);
//             when(emptyProvider.iterator()).thenReturn(Collections.emptyIterator());
//             ServiceLoader<ConfigSourceFactory> emptyFactory = mock(ServiceLoader.class);
//             when(emptyFactory.iterator()).thenReturn(Collections.emptyIterator());
//             sl.when(() -> ServiceLoader.load(eq(ConfigSource.class), any())).thenReturn(csLoader);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any())).thenReturn(emptyProvider);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any())).thenReturn(emptyFactory);
//             List<ConfigSource> result = builder.discoverSources();
//             assertEquals(2, result.size(), "Exactly two ConfigSource instances expected");
//             assertEquals(Arrays.asList(srcA, srcB), result, "The list must contain the ConfigSource mocks in the order returned by ServiceLoader");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Only ConfigSourceProvider services are discovered")
//     void testOnlyConfigSourceProviderImplementations() {
//         ConfigSourceProvider provider = mock(ConfigSourceProvider.class);
//         ConfigSource pSrc1 = mock(ConfigSource.class);
//         ConfigSource pSrc2 = mock(ConfigSource.class);
//         ConfigSource pSrc3 = mock(ConfigSource.class);
//         when(provider.getConfigSources(any())).thenReturn(Arrays.asList(pSrc1, pSrc2, pSrc3));
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<ConfigSource> emptyCs = mock(ServiceLoader.class);
//             when(emptyCs.iterator()).thenReturn(Collections.emptyIterator());
//             ServiceLoader<ConfigSourceProvider> providerLoader = mock(ServiceLoader.class);
//             when(providerLoader.iterator()).thenReturn(Collections.singletonList(provider).iterator());
//             ServiceLoader<ConfigSourceFactory> emptyFactory = mock(ServiceLoader.class);
//             when(emptyFactory.iterator()).thenReturn(Collections.emptyIterator());
//             sl.when(() -> ServiceLoader.load(eq(ConfigSource.class), any())).thenReturn(emptyCs);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any())).thenReturn(providerLoader);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any())).thenReturn(emptyFactory);
//             List<ConfigSource> result = builder.discoverSources();
//             assertEquals(3, result.size(), "Three ConfigSource instances expected from provider");
//             assertEquals(Arrays.asList(pSrc1, pSrc2, pSrc3), result);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Only ConfigSourceFactory services are discovered")
//     void testOnlyConfigSourceFactoryImplementations() {
//         ConfigSourceFactory factory1 = mock(ConfigSourceFactory.class);
//         ConfigSourceFactory factory2 = mock(ConfigSourceFactory.class);
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<ConfigSource> emptyCs = mock(ServiceLoader.class);
//             when(emptyCs.iterator()).thenReturn(Collections.emptyIterator());
//             ServiceLoader<ConfigSourceProvider> emptyProvider = mock(ServiceLoader.class);
//             when(emptyProvider.iterator()).thenReturn(Collections.emptyIterator());
//             ServiceLoader<ConfigSourceFactory> factoryLoader = mock(ServiceLoader.class);
//             when(factoryLoader.iterator()).thenReturn(Arrays.asList(factory1, factory2).iterator());
//             sl.when(() -> ServiceLoader.load(eq(ConfigSource.class), any())).thenReturn(emptyCs);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any())).thenReturn(emptyProvider);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any())).thenReturn(factoryLoader);
//             List<ConfigSource> result = builder.discoverSources();
//             assertEquals(2, result.size(), "Two ConfigurableConfigSource wrappers expected");
//             assertTrue(result.get(0) instanceof ConfigurableConfigSource, "First element must be a ConfigurableConfigSource");
//             assertTrue(result.get(1) instanceof ConfigurableConfigSource, "Second element must be a ConfigurableConfigSource");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Mixed services – ConfigSource, Provider and Factory")
//     void testMixedAllThreeTypes() {
//         // direct ConfigSources
//         ConfigSource src1 = mock(ConfigSource.class);
//         ConfigSource src2 = mock(ConfigSource.class);
//         // provider returning three sources
//         ConfigSourceProvider provider = mock(ConfigSourceProvider.class);
//         ConfigSource p1 = mock(ConfigSource.class);
//         ConfigSource p2 = mock(ConfigSource.class);
//         ConfigSource p3 = mock(ConfigSource.class);
//         when(provider.getConfigSources(any())).thenReturn(Arrays.asList(p1, p2, p3));
//         // two factories
//         ConfigSourceFactory f1 = mock(ConfigSourceFactory.class);
//         ConfigSourceFactory f2 = mock(ConfigSourceFactory.class);
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<ConfigSource> csLoader = mock(ServiceLoader.class);
//             when(csLoader.iterator()).thenReturn(Arrays.asList(src1, src2).iterator());
//             ServiceLoader<ConfigSourceProvider> providerLoader = mock(ServiceLoader.class);
//             when(providerLoader.iterator()).thenReturn(Collections.singletonList(provider).iterator());
//             ServiceLoader<ConfigSourceFactory> factoryLoader = mock(ServiceLoader.class);
//             when(factoryLoader.iterator()).thenReturn(Arrays.asList(f1, f2).iterator());
//             sl.when(() -> ServiceLoader.load(eq(ConfigSource.class), any())).thenReturn(csLoader);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any())).thenReturn(providerLoader);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any())).thenReturn(factoryLoader);
//             List<ConfigSource> result = builder.discoverSources();
//             assertEquals(7, result.size(), "Expected 7 entries (2 + 3 + 2)");
//             // order verification
//             List<Object> expectedOrder = Arrays.asList(src1, src2, p1, p2, p3, f1, f2);
//             for (int i = 0; i < expectedOrder.size(); i++) {
//                 Object expected = expectedOrder.get(i);
//                 Object actual = result.get(i);
//                 if (expected instanceof ConfigSourceFactory) {
//                     assertTrue(actual instanceof ConfigurableConfigSource, "Factory at index " + i + " should be wrapped");
//                 } else {
//                     assertSame(expected, actual, "Element at index " + i + " out of order");
//                 }
//             }
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Provider returns empty collection – only direct sources remain")
//     void testProviderReturnsEmptyCollection() {
//         ConfigSource src = mock(ConfigSource.class);
//         ConfigSourceProvider emptyProvider = mock(ConfigSourceProvider.class);
//         when(emptyProvider.getConfigSources(any())).thenReturn(Collections.emptyList());
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<ConfigSource> csLoader = mock(ServiceLoader.class);
//             when(csLoader.iterator()).thenReturn(Collections.singletonList(src).iterator());
//             ServiceLoader<ConfigSourceProvider> providerLoader = mock(ServiceLoader.class);
//             when(providerLoader.iterator()).thenReturn(Collections.singletonList(emptyProvider).iterator());
//             ServiceLoader<ConfigSourceFactory> emptyFactory = mock(ServiceLoader.class);
//             when(emptyFactory.iterator()).thenReturn(Collections.emptyIterator());
//             sl.when(() -> ServiceLoader.load(eq(ConfigSource.class), any())).thenReturn(csLoader);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any())).thenReturn(providerLoader);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any())).thenReturn(emptyFactory);
//             List<ConfigSource> result = builder.discoverSources();
//             assertEquals(1, result.size());
//             assertSame(src, result.get(0));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("ServiceLoader.load throws ServiceConfigurationError")
//     void testServiceLoaderThrowsError() {
//         ServiceConfigurationError error = new ServiceConfigurationError("boom");
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             sl.when(() -> ServiceLoader.load(eq(ConfigSource.class), any())).thenThrow(error);
//             ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, () -> builder.discoverSources(), "Error should propagate");
//             assertSame(error, thrown);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Duplicate ConfigSource entries are not deduplicated")
//     void testDuplicateConfigSources() {
//         ConfigSource dup = mock(ConfigSource.class);
//         // ServiceLoader returns the same instance three times
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<ConfigSource> csLoader = mock(ServiceLoader.class);
//             when(csLoader.iterator()).thenReturn(Arrays.asList(dup, dup, dup).iterator());
//             ServiceLoader<ConfigSourceProvider> emptyProvider = mock(ServiceLoader.class);
//             when(emptyProvider.iterator()).thenReturn(Collections.emptyIterator());
//             ServiceLoader<ConfigSourceFactory> emptyFactory = mock(ServiceLoader.class);
//             when(emptyFactory.iterator()).thenReturn(Collections.emptyIterator());
//             sl.when(() -> ServiceLoader.load(eq(ConfigSource.class), any())).thenReturn(csLoader);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any())).thenReturn(emptyProvider);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any())).thenReturn(emptyFactory);
//             List<ConfigSource> result = builder.discoverSources();
//             assertEquals(3, result.size());
//             assertTrue(result.stream().allMatch(s -> s == dup), "All entries should be the same mock instance");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Multiple ConfigSourceProvider services are aggregated in order")
//     void testMultipleProvidersOrder() {
//         ConfigSourceProvider providerA = mock(ConfigSourceProvider.class);
//         ConfigSourceProvider providerB = mock(ConfigSourceProvider.class);
//         ConfigSource a1 = mock(ConfigSource.class);
//         ConfigSource a2 = mock(ConfigSource.class);
//         ConfigSource b1 = mock(ConfigSource.class);
//         ConfigSource b2 = mock(ConfigSource.class);
//         ConfigSource b3 = mock(ConfigSource.class);
//         when(providerA.getConfigSources(any())).thenReturn(Arrays.asList(a1, a2));
//         when(providerB.getConfigSources(any())).thenReturn(Arrays.asList(b1, b2, b3));
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<ConfigSource> emptyCs = mock(ServiceLoader.class);
//             when(emptyCs.iterator()).thenReturn(Collections.emptyIterator());
//             ServiceLoader<ConfigSourceProvider> providerLoader = mock(ServiceLoader.class);
//             when(providerLoader.iterator()).thenReturn(Arrays.asList(providerA, providerB).iterator());
//             ServiceLoader<ConfigSourceFactory> emptyFactory = mock(ServiceLoader.class);
//             when(emptyFactory.iterator()).thenReturn(Collections.emptyIterator());
//             sl.when(() -> ServiceLoader.load(eq(ConfigSource.class), any())).thenReturn(emptyCs);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any())).thenReturn(providerLoader);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any())).thenReturn(emptyFactory);
//             List<ConfigSource> result = builder.discoverSources();
//             List<ConfigSource> expected = Arrays.asList(a1, a2, b1, b2, b3);
//             assertEquals(expected, result);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Mixed providers where one returns empty collection")
//     void testMixedProvidersEmptyAndNonEmpty() {
//         ConfigSourceProvider emptyProvider = mock(ConfigSourceProvider.class);
//         ConfigSourceProvider nonEmptyProvider = mock(ConfigSourceProvider.class);
//         ConfigSource n1 = mock(ConfigSource.class);
//         ConfigSource n2 = mock(ConfigSource.class);
//         ConfigSource n3 = mock(ConfigSource.class);
//         when(emptyProvider.getConfigSources(any())).thenReturn(Collections.emptyList());
//         when(nonEmptyProvider.getConfigSources(any())).thenReturn(Arrays.asList(n1, n2, n3));
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<ConfigSource> emptyCs = mock(ServiceLoader.class);
//             when(emptyCs.iterator()).thenReturn(Collections.emptyIterator());
//             ServiceLoader<ConfigSourceProvider> providerLoader = mock(ServiceLoader.class);
//             when(providerLoader.iterator()).thenReturn(Arrays.asList(emptyProvider, nonEmptyProvider).iterator());
//             ServiceLoader<ConfigSourceFactory> emptyFactory = mock(ServiceLoader.class);
//             when(emptyFactory.iterator()).thenReturn(Collections.emptyIterator());
//             sl.when(() -> ServiceLoader.load(eq(ConfigSource.class), any())).thenReturn(emptyCs);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any())).thenReturn(providerLoader);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any())).thenReturn(emptyFactory);
//             List<ConfigSource> result = builder.discoverSources();
//             assertEquals(3, result.size());
//             assertEquals(Arrays.asList(n1, n2, n3), result);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Iterator from ServiceLoader throws after first element")
//     void testServiceLoaderIteratorThrowsMidIteration() {
//         ConfigSource first = mock(ConfigSource.class);
//         RuntimeException boom = new RuntimeException("boom");
//         // custom iterator: first element ok, then throws
//         ServiceLoader<ConfigSource> loaderMock = mock(ServiceLoader.class);
//         when(loaderMock.iterator()).thenReturn(iteratorWithException(Collections.singletonList(first), boom));
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             sl.when(() -> ServiceLoader.load(eq(ConfigSource.class), any())).thenReturn(loaderMock);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any())).thenReturn(mock(ServiceLoader.class));
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any())).thenReturn(mock(ServiceLoader.class));
//             RuntimeException thrown = assertThrows(RuntimeException.class, () -> builder.discoverSources(), "Exception from iterator should propagate");
//             assertSame(boom, thrown);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("ConfigSourceProvider returns null collection – NPE expected")
//     void testProviderReturnsNullCollection() {
//         ConfigSourceProvider provider = mock(ConfigSourceProvider.class);
//         when(provider.getConfigSources(any())).thenReturn(null);
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<ConfigSource> emptyCs = mock(ServiceLoader.class);
//             when(emptyCs.iterator()).thenReturn(Collections.emptyIterator());
//             ServiceLoader<ConfigSourceProvider> providerLoader = mock(ServiceLoader.class);
//             when(providerLoader.iterator()).thenReturn(Collections.singletonList(provider).iterator());
//             ServiceLoader<ConfigSourceFactory> emptyFactory = mock(ServiceLoader.class);
//             when(emptyFactory.iterator()).thenReturn(Collections.emptyIterator());
//             sl.when(() -> ServiceLoader.load(eq(ConfigSource.class), any())).thenReturn(emptyCs);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any())).thenReturn(providerLoader);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any())).thenReturn(emptyFactory);
//             assertThrows(NullPointerException.class, () -> builder.discoverSources(), "Null collection should cause NPE");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("discoverSources() uses the builder's custom ClassLoader")
//     void testCustomClassLoaderIsRespected() throws Exception {
//         // custom loader – we only need a distinct instance to verify equality
//         ClassLoader custom = new ClassLoader(this.getClass().getClassLoader()) {
//         };
//         builder = new SmallRyeConfigBuilder().forClassLoader(custom);
//         ConfigSource src = mock(ConfigSource.class);
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             // verify that ServiceLoader.load receives the custom loader
//             ServiceLoader<ConfigSource> csLoader = mock(ServiceLoader.class);
//             when(csLoader.iterator()).thenReturn(Collections.singletonList(src).iterator());
//             ServiceLoader<ConfigSourceProvider> emptyProvider = mock(ServiceLoader.class);
//             when(emptyProvider.iterator()).thenReturn(Collections.emptyIterator());
//             ServiceLoader<ConfigSourceFactory> emptyFactory = mock(ServiceLoader.class);
//             when(emptyFactory.iterator()).thenReturn(Collections.emptyIterator());
//             sl.when(() -> ServiceLoader.load(eq(ConfigSource.class), eq(custom))).thenReturn(csLoader);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), eq(custom))).thenReturn(emptyProvider);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), eq(custom))).thenReturn(emptyFactory);
//             List<ConfigSource> result = builder.discoverSources();
//             assertEquals(1, result.size());
//             assertSame(src, result.get(0));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Null class loader leads to NullPointerException")
//     void testNullClassLoaderThrowsNPE() throws Exception {
//         // set classLoader to null via the public API (forClassLoader)
//         builder = new SmallRyeConfigBuilder().forClassLoader(null);
//         // No need to mock ServiceLoader – the call to ServiceLoader.load will itself NPE
//         assertThrows(NullPointerException.class, () -> builder.discoverSources(), "Calling discoverSources with null class loader should NPE");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Exception thrown by ConfigSourceProvider propagates")
//     void testProviderThrowsException() {
//         ConfigSourceProvider badProvider = mock(ConfigSourceProvider.class);
//         RuntimeException boom = new RuntimeException("provider failure");
//         when(badProvider.getConfigSources(any())).thenThrow(boom);
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<ConfigSource> emptyCs = mock(ServiceLoader.class);
//             when(emptyCs.iterator()).thenReturn(Collections.emptyIterator());
//             ServiceLoader<ConfigSourceProvider> providerLoader = mock(ServiceLoader.class);
//             when(providerLoader.iterator()).thenReturn(Collections.singletonList(badProvider).iterator());
//             ServiceLoader<ConfigSourceFactory> emptyFactory = mock(ServiceLoader.class);
//             when(emptyFactory.iterator()).thenReturn(Collections.emptyIterator());
//             sl.when(() -> ServiceLoader.load(eq(ConfigSource.class), any())).thenReturn(emptyCs);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any())).thenReturn(providerLoader);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any())).thenReturn(emptyFactory);
//             RuntimeException thrown = assertThrows(RuntimeException.class, () -> builder.discoverSources(), "Provider exception should propagate");
//             assertSame(boom, thrown);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Iterator of provider's collection throws during iteration")
//     void testProviderCollectionIteratorThrows() {
//         ConfigSourceProvider provider = mock(ConfigSourceProvider.class);
//         ConfigSource good = mock(ConfigSource.class);
//         RuntimeException boom = new RuntimeException("iterator failure");
//         // collection whose iterator throws after first element
//         Collection<ConfigSource> coll = new AbstractCollection<ConfigSource>() {
// 
//             @Override
//             public Iterator<ConfigSource> iterator() {
//                 return iteratorWithException(Collections.singletonList(good), boom);
//             }
// 
//             @Override
//             public int size() {
//                 // size is not used by discoverSources
//                 return 2;
//             }
//         };
//         when(provider.getConfigSources(any())).thenReturn(coll);
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<ConfigSource> emptyCs = mock(ServiceLoader.class);
//             when(emptyCs.iterator()).thenReturn(Collections.emptyIterator());
//             ServiceLoader<ConfigSourceProvider> providerLoader = mock(ServiceLoader.class);
//             when(providerLoader.iterator()).thenReturn(Collections.singletonList(provider).iterator());
//             ServiceLoader<ConfigSourceFactory> emptyFactory = mock(ServiceLoader.class);
//             when(emptyFactory.iterator()).thenReturn(Collections.emptyIterator());
//             sl.when(() -> ServiceLoader.load(eq(ConfigSource.class), any())).thenReturn(emptyCs);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any())).thenReturn(providerLoader);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any())).thenReturn(emptyFactory);
//             RuntimeException thrown = assertThrows(RuntimeException.class, () -> builder.discoverSources(), "Iterator exception should propagate");
//             assertSame(boom, thrown);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Iterator of ConfigSourceFactory ServiceLoader throws")
//     void testFactoryLoaderIteratorThrows() {
//         ConfigSourceFactory factory = mock(ConfigSourceFactory.class);
//         RuntimeException boom = new RuntimeException("factory iterator failure");
//         ServiceLoader<ConfigSourceFactory> loaderMock = mock(ServiceLoader.class);
//         when(loaderMock.iterator()).thenReturn(iteratorWithException(Collections.singletonList(factory), boom));
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<ConfigSource> emptyCs = mock(ServiceLoader.class);
//             when(emptyCs.iterator()).thenReturn(Collections.emptyIterator());
//             ServiceLoader<ConfigSourceProvider> emptyProvider = mock(ServiceLoader.class);
//             when(emptyProvider.iterator()).thenReturn(Collections.emptyIterator());
//             sl.when(() -> ServiceLoader.load(eq(ConfigSource.class), any())).thenReturn(emptyCs);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any())).thenReturn(emptyProvider);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any())).thenReturn(loaderMock);
//             RuntimeException thrown = assertThrows(RuntimeException.class, () -> builder.discoverSources(), "Factory iterator exception should propagate");
//             assertSame(boom, thrown);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Exception from ConfigurableConfigSource constructor propagates")
//     void testConfigurableConfigSourceConstructorThrows() {
//         // Simulate failure inside ConfigurableConfigSource by making the factory throw
//         ConfigSourceFactory badFactory = mock(ConfigSourceFactory.class);
//         RuntimeException boom = new RuntimeException("constructor failure");
//         when(badFactory.getConfigSources(any())).thenThrow(boom);
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<ConfigSource> emptyCs = mock(ServiceLoader.class);
//             when(emptyCs.iterator()).thenReturn(Collections.emptyIterator());
//             ServiceLoader<ConfigSourceProvider> emptyProvider = mock(ServiceLoader.class);
//             when(emptyProvider.iterator()).thenReturn(Collections.emptyIterator());
//             ServiceLoader<ConfigSourceFactory> factoryLoader = mock(ServiceLoader.class);
//             when(factoryLoader.iterator()).thenReturn(Collections.singletonList(badFactory).iterator());
//             sl.when(() -> ServiceLoader.load(eq(ConfigSource.class), any())).thenReturn(emptyCs);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any())).thenReturn(emptyProvider);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any())).thenReturn(factoryLoader);
//             RuntimeException thrown = assertThrows(RuntimeException.class, () -> builder.discoverSources(), "Constructor exception should propagate");
//             assertSame(boom, thrown);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("ServiceLoader for ConfigSourceProvider throws ServiceConfigurationError")
//     void testProviderLoaderThrowsError() {
//         ServiceConfigurationError error = new ServiceConfigurationError("provider error");
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<ConfigSource> emptyCs = mock(ServiceLoader.class);
//             when(emptyCs.iterator()).thenReturn(Collections.emptyIterator());
//             sl.when(() -> ServiceLoader.load(eq(ConfigSource.class), any())).thenReturn(emptyCs);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any())).thenThrow(error);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any())).thenReturn(mock(ServiceLoader.class));
//             ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, () -> builder.discoverSources(), "Error should propagate");
//             assertSame(error, thrown);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("ServiceLoader for ConfigSourceFactory throws ServiceConfigurationError")
//     void testFactoryLoaderThrowsError() {
//         ServiceConfigurationError error = new ServiceConfigurationError("factory error");
//         try (MockedStatic<ServiceLoader> sl = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<ConfigSource> emptyCs = mock(ServiceLoader.class);
//             when(emptyCs.iterator()).thenReturn(Collections.emptyIterator());
//             ServiceLoader<ConfigSourceProvider> emptyProvider = mock(ServiceLoader.class);
//             when(emptyProvider.iterator()).thenReturn(Collections.emptyIterator());
//             sl.when(() -> ServiceLoader.load(eq(ConfigSource.class), any())).thenReturn(emptyCs);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceProvider.class), any())).thenReturn(emptyProvider);
//             sl.when(() -> ServiceLoader.load(eq(ConfigSourceFactory.class), any())).thenThrow(error);
//             ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, () -> builder.discoverSources(), "Error should propagate");
//             assertSame(error, thrown);
//         }
//     }
}