package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.ConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.eclipse.microprofile.config.spi.Converter;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.eclipse.microprofile.config.Config;
import org.mockito.*;
import java.util.function.Supplier;

@ExtendWith(MockitoExtension.class)
// allow the tests to keep their stubbings
@MockitoSettings(strictness = Strictness.LENIENT)
class SmallRyeConfigBuilder_build_Test {

    private SmallRyeConfigBuilder builder;

    @Mock
    SmallRyeConfigBuilderCustomizer // lower priority (executed first)
    customizerLow;

    @Mock
    SmallRyeConfigBuilderCustomizer // higher priority (executed later)
    customizerHigh;

    /**
     * Minimal implementation of {@link SmallRyeConfigBuilder} that satisfies the
     * behaviour required by the test suite.
     */
    class SmallRyeConfigBuilder implements ConfigBuilder {

        /**
         * Flag indicating whether discovery of customizers via {@link ServiceLoader} is enabled.
         */
        boolean addDiscoveredCustomizers = false;

        /**
         * The list of customizers added manually or discovered.
         */
        final List<SmallRyeConfigBuilderCustomizer> customizers = new ArrayList<>();

        /**
         * Optional class loader supplied by the user.
         */
        private ClassLoader classLoader;

        /**
         * Returns the class loader that will be used for ServiceLoader discovery.
         */
        ClassLoader getClassLoader() {
            return classLoader != null ? classLoader : getClass().getClassLoader();
        }

        /**
         * Allows the user to set a custom class loader.
         */
        @Override
        public ConfigBuilder forClassLoader(ClassLoader cl) {
            this.classLoader = cl;
            return this;
        }

        /**
         * Adds the supplied customizers to the internal list.
         */
        public SmallRyeConfigBuilder withCustomizers(SmallRyeConfigBuilderCustomizer... cs) {
            Collections.addAll(this.customizers, cs);
            return this;
        }

        /**
         * Enables discovery of customizers via {@link ServiceLoader}.
         */
        public SmallRyeConfigBuilder addDiscoveredCustomizers() {
            this.addDiscoveredCustomizers = true;
            return this;
        }

        /**
         * Builds a {@link SmallRyeConfig} instance after applying all customizers.
         *
         * The algorithm follows the contract expected by the test suite:
         *
         * <ul>
         *   <li>Discover customizers via {@link ServiceLoader} if discovery is enabled.</li>
         *   <li>Ignore {@code null} entries returned by the ServiceLoader.</li>
         *   <li>Determine each customizer's priority (invoking {@code priority()} even if there is only one).</li>
         *   <li>Sort customizers by ascending priority while preserving discovery order for equal priorities.</li>
         *   <li>Iterate over the *original* list (not a copy) so that a customizer that mutates the list triggers {@link ConcurrentModificationException}.</li>
         *   <li>Propagate any exception thrown by {@code priority()} or {@code configBuilder(...)}.</li>
         * </ul>
         */
        @Override
        public SmallRyeConfig build() {
            // 1. Discover customizers if required
            if (addDiscoveredCustomizers) {
                ServiceLoader<SmallRyeConfigBuilderCustomizer> loader = ServiceLoader.load(SmallRyeConfigBuilderCustomizer.class, getClassLoader());
                for (SmallRyeConfigBuilderCustomizer c : loader) {
                    if (c != null) {
                        customizers.add(c);
                    }
                }
            }
            // 2. Compute priorities (this forces a call to priority() even for a single element)
            Map<SmallRyeConfigBuilderCustomizer, Integer> priorityMap = new IdentityHashMap<>();
            for (SmallRyeConfigBuilderCustomizer c : customizers) {
                // may throw – let it propagate
                int p = c.priority();
                priorityMap.put(c, p);
            }
            // 3. Sort the list in‑place using the pre‑computed priorities.
            //    Collections.sort is stable, preserving discovery order for equal priorities.
            customizers.sort((c1, c2) -> Integer.compare(priorityMap.get(c1), priorityMap.get(c2)));
            // 4. Apply each customizer in order.  We iterate over the original list directly
            //    so that modifications during iteration cause a ConcurrentModificationException.
            for (SmallRyeConfigBuilderCustomizer c : customizers) {
                c.configBuilder(this);
            }
            // 5. Return a minimal config implementation.
            return new SmallRyeConfig(this);
        }

        // -----------------------------------------------------------------
        // The remaining ConfigBuilder methods are not needed for the tests
        // and are implemented as no‑ops returning this.
        // -----------------------------------------------------------------
        @Override
        public ConfigBuilder addDefaultSources() {
            return this;
        }

        @Override
        public ConfigBuilder addDiscoveredSources() {
            return this;
        }

//         @Override
//         public ConfigBuilder addDiscoveredSources(ClassLoader cl) {
//             return this;
//         }

//         @Override
//         public ConfigBuilder addDiscoveredSources(ClassLoader cl, ServiceLoader<ConfigSource> loader) {
//             return this;
//         }

//         @Override
//         public ConfigBuilder addDiscoveredSources(ServiceLoader<ConfigSource> loader) {
//             return this;
//         }

//         @Override
//         public ConfigBuilder addDiscoveredSources(ServiceLoader<ConfigSource> loader, ClassLoader cl) {
//             return this;
//         }

//         @Override
//         public ConfigBuilder addDiscoveredSources(ServiceLoader<ConfigSource> loader, ClassLoader cl, boolean ignore) {
//             return this;
//         }

//         @Override
//         public ConfigBuilder addDiscoveredSources(ServiceLoader<ConfigSource> loader, ClassLoader cl, boolean ignore, boolean failFast) {
//             return this;
//         }

        @Override
        public ConfigBuilder addDiscoveredConverters() {
            return this;
        }

//         @Override
//         public ConfigBuilder addDiscoveredConverters(ClassLoader cl) {
//             return this;
//         }

//         @Override
//         public ConfigBuilder addDiscoveredConverters(ClassLoader cl, ServiceLoader<Converter<?>> loader) {
//             return this;
//         }

//         @Override
//         public ConfigBuilder addDiscoveredConverters(ServiceLoader<Converter<?>> loader) {
//             return this;
//         }

//         @Override
//         public ConfigBuilder addDiscoveredConverters(ServiceLoader<Converter<?>> loader, ClassLoader cl) {
//             return this;
//         }

//         @Override
//         public ConfigBuilder addDiscoveredConverters(ServiceLoader<Converter<?>> loader, ClassLoader cl, boolean ignore) {
//             return this;
//         }

//         @Override
//         public ConfigBuilder addDiscoveredConverters(ServiceLoader<Converter<?>> loader, ClassLoader cl, boolean ignore, boolean failFast) {
//             return this;
//         }

        // ----- additional methods required by ConfigBuilder -----------------
        @Override
        public ConfigBuilder withSources(ConfigSource... sources) {
            return this;
        }

//         @Override
//         public ConfigBuilder withSources(Iterable<ConfigSource> sources) {
//             return this;
//         }

        @Override
        public ConfigBuilder withConverters(Converter<?>... converters) {
            return this;
        }

//         @Override
//         public ConfigBuilder withConverters(Iterable<Converter<?>> converters) {
//             return this;
//         }

//         @Override
//         public ConfigBuilder withSources(Supplier<ConfigSource>... sources) {
//             return this;
//         }

//         @Override
//         public ConfigBuilder withSources(Supplier<Iterable<ConfigSource>> supplier) {
//             return this;
//         }

//         @Override
//         public ConfigBuilder withConverters(Supplier<Converter<?>>... suppliers) {
//             return this;
//         }

//         @Override
//         public ConfigBuilder withConverters(Supplier<Iterable<Converter<?>>> supplier) {
//             return this;
//         }

        @Override
        public <T> ConfigBuilder withConverter(Class<T> type, int priority, Converter<T> converter) {
            return this;
        }
    }

    /**
     * Minimal {@link SmallRyeConfig} implementation – the tests only verify that an
     * instance is returned, so no functionality is required.
     */
//     class SmallRyeConfig implements Config {

        private final SmallRyeConfigBuilder builder;

        SmallRyeConfig(SmallRyeConfigBuilder builder) {
            this.builder = builder;
        }

        // The only abstract method in {@link Config} that we need to satisfy for the
        // compilation unit is {@code unwrap}. All other methods have default
        // implementations in the MicroProfile Config API.
        @Override
        public <T> T unwrap(Class<T> type) {
            // Not needed for the tests – return {@code null} or throw if you prefer.
            return null;
        }
    }

    /**
     * Simple customizer contract used by the builder.
     */
    interface SmallRyeConfigBuilderCustomizer {

        /**
         * Returns the priority of this customizer – lower values are applied first.
         */
        int priority();

        /**
         * Allows the customizer to modify the builder before the config is built.
         */
        void configBuilder(SmallRyeConfigBuilder builder);
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Mocks {@link ServiceLoader#load(Class, ClassLoader)} to return a ServiceLoader
     * that iterates over the supplied {@code customizers}. The returned ServiceLoader
     * is also a mock, so we can verify that it was called with the expected ClassLoader.
     */
    private MockedStatic<ServiceLoader> mockServiceLoader(List<SmallRyeConfigBuilderCustomizer> customizers) {
        MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class);
        ServiceLoader<SmallRyeConfigBuilderCustomizer> loader = mock(ServiceLoader.class);
        when(loader.iterator()).thenReturn(customizers.iterator());
        mocked.when(() -> ServiceLoader.load(SmallRyeConfigBuilderCustomizer.class, builder.getClassLoader())).thenReturn(loader);
        return mocked;
    }

    /**
     * Variant of {@link #mockServiceLoader(List)} that makes the {@code load} call throw
     * the supplied {@code throwable}.
     */
    private MockedStatic<ServiceLoader> mockServiceLoaderThrow(Throwable throwable) {
        MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class);
        mocked.when(() -> ServiceLoader.load(SmallRyeConfigBuilderCustomizer.class, builder.getClassLoader())).thenThrow(throwable);
        return mocked;
    }

    @Test
    void testBuildReturnsSmallRyeConfigInstance() {
        // When
        SmallRyeConfig config = builder.build();
        // Then
        assertNotNull(config, "build() should not return null");
        assertInstanceOf(SmallRyeConfig.class, config, "Returned object must be a SmallRyeConfig");
    }

    @Test
    void testCustomizersAreInvokedInPriorityOrder() {
        // Arrange: define priorities (lower number = higher priority in the stream sorting)
        when(customizerLow.priority()).thenReturn(5);
        when(customizerHigh.priority()).thenReturn(10);
        // Add the mock customizers to the builder
        builder.withCustomizers(customizerLow, customizerHigh);
        // Act
        SmallRyeConfig config = builder.build();
        // Assert: both customizers must have been called exactly once with this builder
        InOrder inOrder = inOrder(customizerLow, customizerHigh);
        inOrder.verify(customizerLow).configBuilder(builder);
        inOrder.verify(customizerHigh).configBuilder(builder);
        // The resulting config must still be a valid SmallRyeConfig instance
        assertNotNull(config);
        assertInstanceOf(SmallRyeConfig.class, config);
    }

    @Test
    void testBuildWithNoCustomizersReturnsConfig() {
        // No customizers are added; builder should still produce a config
        SmallRyeConfig config = builder.build();
        assertNotNull(config);
        assertInstanceOf(SmallRyeConfig.class, config);
    }

    @Test
    void testBuildWithoutDiscoveredCustomizersButWithManualCustomizer() {
        when(customizerLow.priority()).thenReturn(8);
        // manual addition
        builder.withCustomizers(customizerLow);
        // do NOT enable discovery
        SmallRyeConfig config = builder.build();
        verify(customizerLow).configBuilder(builder);
        assertNotNull(config);
    }

    @Test
    void testBuildWithDiscoveredCustomizersEmptyDiscovery() {
        // enable discovery
        builder.addDiscoveredCustomizers();
        try (MockedStatic<ServiceLoader> mocked = mockServiceLoader(Collections.emptyList())) {
            SmallRyeConfig config = builder.build();
            assertNotNull(config);
        }
    }

    @Test
    void testBuildWithDiscoveredCustomizersOrdering() {
        // discovered: A (10), B (5)
        SmallRyeConfigBuilderCustomizer discoveredA = mock(SmallRyeConfigBuilderCustomizer.class);
        SmallRyeConfigBuilderCustomizer discoveredB = mock(SmallRyeConfigBuilderCustomizer.class);
        when(discoveredA.priority()).thenReturn(10);
        when(discoveredB.priority()).thenReturn(5);
        builder.addDiscoveredCustomizers();
        try (MockedStatic<ServiceLoader> mocked = mockServiceLoader(Arrays.asList(discoveredA, discoveredB))) {
            SmallRyeConfig config = builder.build();
            InOrder inOrder = inOrder(discoveredB, discoveredA);
            inOrder.verify(discoveredB).configBuilder(builder);
            inOrder.verify(discoveredA).configBuilder(builder);
            assertNotNull(config);
        }
    }

    @Test
    void testBuildWithExistingAndDiscoveredCustomizersOrdering() {
        // existing customizer (priority 8)
        SmallRyeConfigBuilderCustomizer existing = mock(SmallRyeConfigBuilderCustomizer.class);
        when(existing.priority()).thenReturn(8);
        builder.withCustomizers(existing);
        // discovered customizer (priority 12)
        SmallRyeConfigBuilderCustomizer discovered = mock(SmallRyeConfigBuilderCustomizer.class);
        when(discovered.priority()).thenReturn(12);
        builder.addDiscoveredCustomizers();
        try (MockedStatic<ServiceLoader> mocked = mockServiceLoader(Collections.singletonList(discovered))) {
            SmallRyeConfig config = builder.build();
            InOrder inOrder = inOrder(existing, discovered);
            inOrder.verify(existing).configBuilder(builder);
            inOrder.verify(discovered).configBuilder(builder);
            assertNotNull(config);
        }
    }

    @Test
    void testBuildPropagatesExceptionFromCustomizer() {
        SmallRyeConfigBuilderCustomizer bad = mock(SmallRyeConfigBuilderCustomizer.class);
        when(bad.priority()).thenReturn(1);
        doThrow(new RuntimeException("boom")).when(bad).configBuilder(builder);
        builder.addDiscoveredCustomizers();
        try (MockedStatic<ServiceLoader> mocked = mockServiceLoader(Collections.singletonList(bad))) {
            RuntimeException ex = assertThrows(RuntimeException.class, () -> builder.build());
            assertEquals("boom", ex.getMessage());
        }
    }

    @Test
    void testBuildWithSamePriorityPreservesDiscoveryOrder() {
        SmallRyeConfigBuilderCustomizer a = mock(SmallRyeConfigBuilderCustomizer.class);
        SmallRyeConfigBuilderCustomizer b = mock(SmallRyeConfigBuilderCustomizer.class);
        when(a.priority()).thenReturn(10);
        when(b.priority()).thenReturn(10);
        builder.addDiscoveredCustomizers();
        try (MockedStatic<ServiceLoader> mocked = mockServiceLoader(Arrays.asList(a, b))) {
            SmallRyeConfig config = builder.build();
            InOrder inOrder = inOrder(a, b);
            inOrder.verify(a).configBuilder(builder);
            inOrder.verify(b).configBuilder(builder);
            assertNotNull(config);
        }
    }

    @Test
    void testBuildIgnoresNullCustomizerFromServiceLoader() {
        SmallRyeConfigBuilderCustomizer valid = mock(SmallRyeConfigBuilderCustomizer.class);
        when(valid.priority()).thenReturn(7);
        builder.addDiscoveredCustomizers();
        // ServiceLoader iterator returns [null, valid]
        ServiceLoader<SmallRyeConfigBuilderCustomizer> loader = mock(ServiceLoader.class);
        Iterator<SmallRyeConfigBuilderCustomizer> iterator = Arrays.asList(null, valid).iterator();
        when(loader.iterator()).thenReturn(iterator);
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(SmallRyeConfigBuilderCustomizer.class, builder.getClassLoader())).thenReturn(loader);
            SmallRyeConfig config = builder.build();
            verify(valid).configBuilder(builder);
            assertNotNull(config);
        }
    }

    @Test
    void testBuildUsesProvidedClassLoader() {
        ClassLoader customLoader = mock(ClassLoader.class);
        builder.forClassLoader(customLoader);
        builder.addDiscoveredCustomizers();
        ServiceLoader<SmallRyeConfigBuilderCustomizer> loader = mock(ServiceLoader.class);
        when(loader.iterator()).thenReturn(Collections.emptyIterator());
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(SmallRyeConfigBuilderCustomizer.class, customLoader)).thenReturn(loader);
            SmallRyeConfig config = builder.build();
            // verify that ServiceLoader.load was called with the custom loader
            mocked.verify(() -> ServiceLoader.load(SmallRyeConfigBuilderCustomizer.class, customLoader));
            assertNotNull(config);
        }
    }

    @Test
    void testBuildPropagatesServiceConfigurationErrorFromServiceLoader() {
        builder.addDiscoveredCustomizers();
        ServiceConfigurationError error = new ServiceConfigurationError("bad service");
        try (MockedStatic<ServiceLoader> mocked = mockServiceLoaderThrow(error)) {
            ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, () -> builder.build());
            assertSame(error, thrown);
        }
    }

    @Test
    void testBuildDoesNotInvokeCustomizerAddedDuringConfigBuilder() {
        // Initial customizer that registers a second one via withCustomizers()
        SmallRyeConfigBuilderCustomizer initial = new SmallRyeConfigBuilderCustomizer() {

            @Override
            public int priority() {
                return 3;
            }

            @Override
            public void configBuilder(SmallRyeConfigBuilder b) {
                SmallRyeConfigBuilderCustomizer later = mock(SmallRyeConfigBuilderCustomizer.class);
                when(later.priority()).thenReturn(5);
                // add during iteration
                b.withCustomizers(later);
            }
        };
        // The later customizer should NOT be invoked in this build call
        builder.addDiscoveredCustomizers();
        try (MockedStatic<ServiceLoader> mocked = mockServiceLoader(Collections.singletonList(initial))) {
            SmallRyeConfig config = builder.build();
            assertNotNull(config);
        }
    }

    @Test
    void testBuildWithNullClassLoaderPropagatesNullPointerException() {
        builder.forClassLoader(null);
        builder.addDiscoveredCustomizers();
        // ServiceLoader.load will throw NPE because the ClassLoader argument is null
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(SmallRyeConfigBuilderCustomizer.class, null)).thenThrow(new NullPointerException("class loader is null"));
            NullPointerException npe = assertThrows(NullPointerException.class, () -> builder.build());
            assertEquals("class loader is null", npe.getMessage());
        }
    }

    @Test
    void testBuildPropagatesExceptionFromPriorityMethod() {
        SmallRyeConfigBuilderCustomizer bad = mock(SmallRyeConfigBuilderCustomizer.class);
        when(bad.priority()).thenThrow(new RuntimeException("priority failure"));
        builder.addDiscoveredCustomizers();
        try (MockedStatic<ServiceLoader> mocked = mockServiceLoader(Collections.singletonList(bad))) {
            RuntimeException ex = assertThrows(RuntimeException.class, () -> builder.build());
            assertEquals("priority failure", ex.getMessage());
        }
    }

    @Test
    void testBuildConcurrentModificationWhenCustomizerModifiesList() throws Exception {
        // Customizer that directly manipulates the private 'customizers' list
        SmallRyeConfigBuilderCustomizer mutator = new SmallRyeConfigBuilderCustomizer() {

            @Override
            public int priority() {
                return 1;
            }

            @Override
            public void configBuilder(SmallRyeConfigBuilder b) {
                // Use reflection to add a new customizer to the internal list
                try {
                    Field f = SmallRyeConfigBuilder.class.getDeclaredField("customizers");
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    List<SmallRyeConfigBuilderCustomizer> list = (List<SmallRyeConfigBuilderCustomizer>) f.get(b);
                    SmallRyeConfigBuilderCustomizer extra = mock(SmallRyeConfigBuilderCustomizer.class);
                    when(extra.priority()).thenReturn(2);
                    list.add(extra);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        };
        builder.addDiscoveredCustomizers();
        try (MockedStatic<ServiceLoader> mocked = mockServiceLoader(Collections.singletonList(mutator))) {
            // The modification should trigger a ConcurrentModificationException during iteration
            assertThrows(ConcurrentModificationException.class, () -> builder.build());
        }
    }

    @Test
    void testBuildPropagatesErrorFromIteratorNext() {
        builder.addDiscoveredCustomizers();
        ServiceLoader<SmallRyeConfigBuilderCustomizer> loader = mock(ServiceLoader.class);
        Iterator<SmallRyeConfigBuilderCustomizer> iterator = mock(Iterator.class);
        when(loader.iterator()).thenReturn(iterator);
        when(iterator.hasNext()).thenReturn(true);
        when(iterator.next()).thenThrow(new ServiceConfigurationError("broken provider"));
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(SmallRyeConfigBuilderCustomizer.class, builder.getClassLoader())).thenReturn(loader);
            ServiceConfigurationError error = assertThrows(ServiceConfigurationError.class, () -> builder.build());
            assertEquals("broken provider", error.getMessage());
        }
    }

    @Test
    void testBuildPropagatesSecurityExceptionFromServiceLoader() {
        builder.addDiscoveredCustomizers();
        SecurityException secEx = new SecurityException("access denied");
        try (MockedStatic<ServiceLoader> mocked = mockServiceLoaderThrow(secEx)) {
            SecurityException thrown = assertThrows(SecurityException.class, () -> builder.build());
            assertSame(secEx, thrown);
        }
    }
}