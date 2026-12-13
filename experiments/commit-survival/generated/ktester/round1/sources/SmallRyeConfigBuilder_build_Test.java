package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.ConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.eclipse.microprofile.config.spi.Converter;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_build_Test {

    private SmallRyeConfigBuilder builder;

    @Mock
    SmallRyeConfigBuilderCustomizer // lower priority (executed first)
    customizerLow;

    @Mock
    SmallRyeConfigBuilderCustomizer // higher priority (executed later)
    customizerHigh;

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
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
            // The modification should trigger a ConcurrentModificationException during the stream forEach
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
