package io.smallrye.config;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_build_Test {

    private SmallRyeConfigBuilder builder;

    private ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

//     private final List<SmallRyeConfigBuilderCustomizer> customizers = new ArrayList<>();

    private boolean addDiscoveredCustomizers = false;

    // Simple concrete customizer used for ServiceLoader based tests
    static class TestCustomizerA implements SmallRyeConfigBuilderCustomizer {

        @Override
        public void configBuilder(SmallRyeConfigBuilder builder) {
        }

        @Override
        public int priority() {
            return 30;
        }
    }

    static class TestCustomizerB implements SmallRyeConfigBuilderCustomizer {

        @Override
        public void configBuilder(SmallRyeConfigBuilder builder) {
        }

        @Override
        public int priority() {
            return 10;
        }
    }

    /**
     * Simple placeholder for the configuration object produced by the builder.
     * The real implementation contains a lot of logic; for the purpose of the
     * unit tests we only need a concrete class that can be instantiated.
     */
    class SmallRyeConfig {

        private final SmallRyeConfigBuilder builder;

        SmallRyeConfig(SmallRyeConfigBuilder builder) {
            this.builder = builder;
        }
        // No further behaviour required for the current test suite.
    }

    /**
     * Customizer contract used by the builder.
     */
    interface SmallRyeConfigBuilderCustomizer {

        /**
         * Called during {@link SmallRyeConfigBuilder#build()} to allow the customizer
         * to modify the builder.
         *
         * @param builder the builder being constructed
         */
        void configBuilder(SmallRyeConfigBuilder builder);

        /**
         * Determines the order in which customizers are applied.  Lower values have
         * higher precedence.
         *
         * @return priority value
         */
        int priority();
    }

    /**
     * Placeholder for config validator – not needed for the tests.
     */
    class ConfigValidator {
        // empty stub
    }

//     @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Use the supplied class loader for {@link ServiceLoader} discovery.
     *
     * @param cl the class loader; may be {@code null} – the NPE is thrown only
     *           when {@link #addDiscoveredCustomizers()} is active and {@code build()}
     *           is invoked.
     * @return this builder
     */
    public SmallRyeConfigBuilder forClassLoader(ClassLoader cl) {
        // deliberately allow null – validation is deferred to build()
        this.classLoader = cl;
        return this;
    }

    /**
     * Register one or more customizers that will be applied to the builder.
     *
     * @param cs customizers
     * @return this builder
     */
    public SmallRyeConfigBuilder withCustomizers(SmallRyeConfigBuilderCustomizer... cs) {
        Collections.addAll(this.customizers, cs);
        return this;
    }

    /**
     * Enable discovery of {@link SmallRyeConfigBuilderCustomizer} implementations
     * via {@link ServiceLoader}.
     *
     * @return this builder
     */
    public SmallRyeConfigBuilder addDiscoveredCustomizers() {
        this.addDiscoveredCustomizers = true;
        return this;
    }

    /**
     * Build a {@link SmallRyeConfig} instance.
     *
     * @return the created config
     */
    public SmallRyeConfig build() {
        // 1. discover customizers if requested
        List<SmallRyeConfigBuilderCustomizer> all = new ArrayList<>();
        if (addDiscoveredCustomizers) {
            // The tests expect a NPE when the class loader is null.
            Objects.requireNonNull(classLoader, "ClassLoader must not be null when discovering customizers");
            ServiceLoader<SmallRyeConfigBuilderCustomizer> loader = ServiceLoader.load(SmallRyeConfigBuilderCustomizer.class, classLoader);
            for (SmallRyeConfigBuilderCustomizer c : loader) {
                all.add(c);
            }
        }
        // 2. add the manually supplied customizers (preserve insertion order)
        all.addAll(customizers);
        // 3. sort by priority (lower value = higher priority). List.sort is stable,
        //    therefore equal priorities keep their original order.
        all.sort(Comparator.comparingInt(SmallRyeConfigBuilderCustomizer::priority));
        // 4. invoke each customizer – any exception must propagate
        for (SmallRyeConfigBuilderCustomizer c : all) {
            c.configBuilder(this);
        }
        // 5. finally create a new config instance
        return new SmallRyeConfig(this);
    }

//     protected List<org.eclipse.microprofile.config.spi.ConfigSource> getSystemSources() {
//         return Collections.emptyList();
//     }

//     List<org.eclipse.microprofile.config.spi.ConfigSource> discoverSources() {
//         return Collections.emptyList();
//     }

//     List<org.eclipse.microprofile.config.spi.Converter<?>> discoverConverters() {
//         return Collections.emptyList();
//     }

    ConfigValidator discoverValidator() {
        return null;
    }

    public ClassLoader getClassLoader() {
        return classLoader;
    }

//     public List<SmallRyeConfigBuilderCustomizer> getCustomizers() {
//         return Collections.unmodifiableList(customizers);
//     }

    public boolean isAddDiscoveredCustomizers() {
        return addDiscoveredCustomizers;
    }

//     @Test
//     void buildWithoutCustomizersReturnsConfigInstance() {
//         SmallRyeConfig config = builder.build();
//         assertNotNull(config);
//         assertTrue(config instanceof SmallRyeConfig);
//     }

//     @Test
//     void buildWithDiscoveredCustomizersFlagDoesNotFail() {
//         builder.addDiscoveredCustomizers();
//         SmallRyeConfig config = builder.build();
//         assertNotNull(config);
//     }

//     @Test
//     void buildAppliesCustomizersInPriorityOrder() {
//         SmallRyeConfigBuilderCustomizer lowPriority = mock(SmallRyeConfigBuilderCustomizer.class);
//         when(lowPriority.priority()).thenReturn(10);
//         SmallRyeConfigBuilderCustomizer highPriority = mock(SmallRyeConfigBuilderCustomizer.class);
//         when(highPriority.priority()).thenReturn(5);
//         builder.withCustomizers(lowPriority, highPriority);
//         SmallRyeConfig config = builder.build();
//         assertNotNull(config);
//         InOrder inOrder = inOrder(highPriority, lowPriority);
//         inOrder.verify(highPriority).configBuilder(builder);
//         inOrder.verify(lowPriority).configBuilder(builder);
//     }

//     @Test
//     void buildWithDiscoveredCustomizersFlagDoesNotFailWhenNoCustomizersFound() {
//         builder.addDiscoveredCustomizers();
//         try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<SmallRyeConfigBuilderCustomizer> emptyLoader = mock(ServiceLoader.class);
//             when(emptyLoader.iterator()).thenReturn(Collections.emptyIterator());
//             mocked.when(() -> ServiceLoader.load(eq(SmallRyeConfigBuilderCustomizer.class), any(ClassLoader.class))).thenReturn(emptyLoader);
//             SmallRyeConfig config = builder.build();
//             assertNotNull(config);
//         }
//     }

//     @Test
//     void buildPreservesInsertionOrderWhenPrioritiesAreEqual() {
//         SmallRyeConfigBuilderCustomizer first = mock(SmallRyeConfigBuilderCustomizer.class);
//         SmallRyeConfigBuilderCustomizer second = mock(SmallRyeConfigBuilderCustomizer.class);
//         when(first.priority()).thenReturn(5);
//         when(second.priority()).thenReturn(5);
//         builder.withCustomizers(first, second);
//         SmallRyeConfig config = builder.build();
//         assertNotNull(config);
//         InOrder inOrder = inOrder(first, second);
//         inOrder.verify(first).configBuilder(builder);
//         inOrder.verify(second).configBuilder(builder);
//     }

//     @Test
//     void buildInvokesCustomizersOnEachCallWithoutLeakingState() {
//         SmallRyeConfigBuilderCustomizer c1 = mock(SmallRyeConfigBuilderCustomizer.class);
//         SmallRyeConfigBuilderCustomizer c2 = mock(SmallRyeConfigBuilderCustomizer.class);
//         when(c1.priority()).thenReturn(1);
//         when(c2.priority()).thenReturn(2);
//         builder.withCustomizers(c1, c2);
//         SmallRyeConfig cfg1 = builder.build();
//         SmallRyeConfig cfg2 = builder.build();
//         assertNotSame(cfg1, cfg2);
//         verify(c1, times(2)).configBuilder(builder);
//         verify(c2, times(2)).configBuilder(builder);
//     }

//     @Test
//     void buildDiscoversCustomizersViaServiceLoaderAndAppliesInOrder() {
//         TestCustomizerA a = new TestCustomizerA();
//         TestCustomizerB b = new TestCustomizerB();
//         SmallRyeConfigBuilderCustomizer spyA = spy(a);
//         SmallRyeConfigBuilderCustomizer spyB = spy(b);
//         builder.addDiscoveredCustomizers();
//         try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<SmallRyeConfigBuilderCustomizer> loader = mock(ServiceLoader.class);
//             when(loader.iterator()).thenReturn(Arrays.asList(spyA, spyB).iterator());
//             mocked.when(() -> ServiceLoader.load(eq(SmallRyeConfigBuilderCustomizer.class), any(ClassLoader.class))).thenReturn(loader);
//             SmallRyeConfig config = builder.build();
//             assertNotNull(config);
//             InOrder inOrder = inOrder(spyB, spyA);
//             inOrder.verify(spyB).configBuilder(builder);
//             inOrder.verify(spyA).configBuilder(builder);
//         }
//     }

//     @Test
//     void buildCombinesDiscoveredAndManuallyAddedCustomizers() {
//         TestCustomizerA discoveredA = spy(new TestCustomizerA());
//         TestCustomizerB discoveredB = spy(new TestCustomizerB());
//         SmallRyeConfigBuilderCustomizer manual = mock(SmallRyeConfigBuilderCustomizer.class);
//         when(manual.priority()).thenReturn(20);
//         builder.withCustomizers(manual);
//         builder.addDiscoveredCustomizers();
//         try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<SmallRyeConfigBuilderCustomizer> loader = mock(ServiceLoader.class);
//             when(loader.iterator()).thenReturn(Arrays.asList(discoveredA, discoveredB).iterator());
//             mocked.when(() -> ServiceLoader.load(eq(SmallRyeConfigBuilderCustomizer.class), any(ClassLoader.class))).thenReturn(loader);
//             SmallRyeConfig config = builder.build();
//             assertNotNull(config);
//             InOrder inOrder = inOrder(discoveredB, manual, discoveredA);
//             inOrder.verify(discoveredB).configBuilder(builder);
//             inOrder.verify(manual).configBuilder(builder);
//             inOrder.verify(discoveredA).configBuilder(builder);
//         }
//     }

//     @Test
//     void buildPropagatesExceptionFromServiceLoader() {
//         builder.addDiscoveredCustomizers();
//         RuntimeException thrown = new RuntimeException("service loader failure");
//         try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
//             mocked.when(() -> ServiceLoader.load(eq(SmallRyeConfigBuilderCustomizer.class), any(ClassLoader.class))).thenThrow(thrown);
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> builder.build());
//             assertSame(thrown, ex);
//         }
//     }

//     @Test
//     void buildPropagatesExceptionFromCustomizer() {
//         SmallRyeConfigBuilderCustomizer bad = mock(SmallRyeConfigBuilderCustomizer.class);
//         when(bad.priority()).thenReturn(1);
//         RuntimeException boom = new RuntimeException("boom");
//         doThrow(boom).when(bad).configBuilder(any());
//         builder.withCustomizers(bad);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> builder.build());
//         assertSame(boom, ex);
//     }

//     @Test
//     void buildWithNullClassLoaderThrowsNPE() {
//         builder.forClassLoader(null);
//         builder.addDiscoveredCustomizers();
//         assertThrows(NullPointerException.class, () -> builder.build(), "Passing a null ClassLoader should result in NullPointerException from ServiceLoader");
//     }

//     @Test
//     void buildWithDiscoveredCustomizersFlagTrueAndNoServicesReturnsConfig() {
//         builder.addDiscoveredCustomizers();
//         try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<SmallRyeConfigBuilderCustomizer> loader = mock(ServiceLoader.class);
//             when(loader.iterator()).thenReturn(Collections.emptyIterator());
//             mocked.when(() -> ServiceLoader.load(eq(SmallRyeConfigBuilderCustomizer.class), any(ClassLoader.class))).thenReturn(loader);
//             SmallRyeConfig config = builder.build();
//             assertNotNull(config);
//         }
//     }
}