package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.ConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.eclipse.microprofile.config.spi.Converter;
import org.mockito.*;
import java.lang.reflect.Type;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_build_Test {

    private SmallRyeConfigBuilder builder;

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

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    @Test
    void buildWithoutCustomizersReturnsConfigInstance() {
        SmallRyeConfig config = builder.build();
        assertNotNull(config);
        assertTrue(config instanceof SmallRyeConfig);
    }

    @Test
    void buildWithDiscoveredCustomizersFlagDoesNotFail() {
        builder.addDiscoveredCustomizers();
        SmallRyeConfig config = builder.build();
        assertNotNull(config);
    }

    @Test
    void buildAppliesCustomizersInPriorityOrder() {
        SmallRyeConfigBuilderCustomizer lowPriority = mock(SmallRyeConfigBuilderCustomizer.class);
        when(lowPriority.priority()).thenReturn(10);
        SmallRyeConfigBuilderCustomizer highPriority = mock(SmallRyeConfigBuilderCustomizer.class);
        when(highPriority.priority()).thenReturn(5);
        builder.withCustomizers(lowPriority, highPriority);
        SmallRyeConfig config = builder.build();
        assertNotNull(config);
        InOrder inOrder = inOrder(highPriority, lowPriority);
        inOrder.verify(highPriority).configBuilder(builder);
        inOrder.verify(lowPriority).configBuilder(builder);
    }

    @Test
    void buildWithDiscoveredCustomizersFlagDoesNotFailWhenNoCustomizersFound() {
        builder.addDiscoveredCustomizers();
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            ServiceLoader<SmallRyeConfigBuilderCustomizer> emptyLoader = mock(ServiceLoader.class);
            when(emptyLoader.iterator()).thenReturn(Collections.emptyIterator());
            mocked.when(() -> ServiceLoader.load(eq(SmallRyeConfigBuilderCustomizer.class), any(ClassLoader.class))).thenReturn(emptyLoader);
            SmallRyeConfig config = builder.build();
            assertNotNull(config);
        }
    }

    @Test
    void buildPreservesInsertionOrderWhenPrioritiesAreEqual() {
        SmallRyeConfigBuilderCustomizer first = mock(SmallRyeConfigBuilderCustomizer.class);
        SmallRyeConfigBuilderCustomizer second = mock(SmallRyeConfigBuilderCustomizer.class);
        when(first.priority()).thenReturn(5);
        when(second.priority()).thenReturn(5);
        builder.withCustomizers(first, second);
        SmallRyeConfig config = builder.build();
        assertNotNull(config);
        InOrder inOrder = inOrder(first, second);
        inOrder.verify(first).configBuilder(builder);
        inOrder.verify(second).configBuilder(builder);
    }

    @Test
    void buildInvokesCustomizersOnEachCallWithoutLeakingState() {
        SmallRyeConfigBuilderCustomizer c1 = mock(SmallRyeConfigBuilderCustomizer.class);
        SmallRyeConfigBuilderCustomizer c2 = mock(SmallRyeConfigBuilderCustomizer.class);
        when(c1.priority()).thenReturn(1);
        when(c2.priority()).thenReturn(2);
        builder.withCustomizers(c1, c2);
        SmallRyeConfig cfg1 = builder.build();
        SmallRyeConfig cfg2 = builder.build();
        assertNotSame(cfg1, cfg2);
        verify(c1, times(2)).configBuilder(builder);
        verify(c2, times(2)).configBuilder(builder);
    }

    @Test
    void buildDiscoversCustomizersViaServiceLoaderAndAppliesInOrder() {
        TestCustomizerA a = new TestCustomizerA();
        TestCustomizerB b = new TestCustomizerB();
        SmallRyeConfigBuilderCustomizer spyA = spy(a);
        SmallRyeConfigBuilderCustomizer spyB = spy(b);
        builder.addDiscoveredCustomizers();
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            ServiceLoader<SmallRyeConfigBuilderCustomizer> loader = mock(ServiceLoader.class);
            when(loader.iterator()).thenReturn(Arrays.asList(spyA, spyB).iterator());
            mocked.when(() -> ServiceLoader.load(eq(SmallRyeConfigBuilderCustomizer.class), any(ClassLoader.class))).thenReturn(loader);
            SmallRyeConfig config = builder.build();
            assertNotNull(config);
            InOrder inOrder = inOrder(spyB, spyA);
            inOrder.verify(spyB).configBuilder(builder);
            inOrder.verify(spyA).configBuilder(builder);
        }
    }

    @Test
    void buildCombinesDiscoveredAndManuallyAddedCustomizers() {
        TestCustomizerA discoveredA = spy(new TestCustomizerA());
        TestCustomizerB discoveredB = spy(new TestCustomizerB());
        SmallRyeConfigBuilderCustomizer manual = mock(SmallRyeConfigBuilderCustomizer.class);
        when(manual.priority()).thenReturn(20);
        builder.withCustomizers(manual);
        builder.addDiscoveredCustomizers();
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            ServiceLoader<SmallRyeConfigBuilderCustomizer> loader = mock(ServiceLoader.class);
            when(loader.iterator()).thenReturn(Arrays.asList(discoveredA, discoveredB).iterator());
            mocked.when(() -> ServiceLoader.load(eq(SmallRyeConfigBuilderCustomizer.class), any(ClassLoader.class))).thenReturn(loader);
            SmallRyeConfig config = builder.build();
            assertNotNull(config);
            InOrder inOrder = inOrder(discoveredB, manual, discoveredA);
            inOrder.verify(discoveredB).configBuilder(builder);
            inOrder.verify(manual).configBuilder(builder);
            inOrder.verify(discoveredA).configBuilder(builder);
        }
    }

    @Test
    void buildPropagatesExceptionFromServiceLoader() {
        builder.addDiscoveredCustomizers();
        RuntimeException thrown = new RuntimeException("service loader failure");
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(eq(SmallRyeConfigBuilderCustomizer.class), any(ClassLoader.class))).thenThrow(thrown);
            RuntimeException ex = assertThrows(RuntimeException.class, () -> builder.build());
            assertSame(thrown, ex);
        }
    }

    @Test
    void buildPropagatesExceptionFromCustomizer() {
        SmallRyeConfigBuilderCustomizer bad = mock(SmallRyeConfigBuilderCustomizer.class);
        when(bad.priority()).thenReturn(1);
        RuntimeException boom = new RuntimeException("boom");
        doThrow(boom).when(bad).configBuilder(any());
        builder.withCustomizers(bad);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> builder.build());
        assertSame(boom, ex);
    }

//     @Test
//     void buildUsesProvidedClassLoaderForServiceLoaderDiscovery() throws Exception {
//         URL[] urls = {};
//         URLClassLoader customLoader = new URLClassLoader(urls, null);
//         TestCustomizerA customizer = spy(new TestCustomizerA());
//         builder.forClassLoader(customLoader);
//         builder.addDiscoveredCustomizers();
//         try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
//             ServiceLoader<SmallRyeConfigBuilderCustomizer> loader = mock(ServiceLoader.class);
//             when(loader.iterator()).thenReturn(Collections.singleton(customizer).iterator());
//             mocked.when(() -> ServiceLoader.load(eq(SmallRyeConfigBuilderCustomizer.class), eq(customLoader))).thenReturn(loader);
//             SmallRyeConfig config = builder.build();
//             assertNotNull(config);
//             verify(customizer).configBuilder(builder);
//         } finally {
//             customLoader.close();
//         }
//     }

    @Test
    void buildWithNullClassLoaderThrowsNPE() {
        builder.forClassLoader(null);
        builder.addDiscoveredCustomizers();
        assertThrows(NullPointerException.class, () -> builder.build(), "Passing a null ClassLoader should result in NullPointerException from ServiceLoader");
    }

    @Test
    void buildWithDiscoveredCustomizersFlagTrueAndNoServicesReturnsConfig() {
        builder.addDiscoveredCustomizers();
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            ServiceLoader<SmallRyeConfigBuilderCustomizer> loader = mock(ServiceLoader.class);
            when(loader.iterator()).thenReturn(Collections.emptyIterator());
            mocked.when(() -> ServiceLoader.load(eq(SmallRyeConfigBuilderCustomizer.class), any(ClassLoader.class))).thenReturn(loader);
            SmallRyeConfig config = builder.build();
            assertNotNull(config);
        }
    }
}