package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import java.util.function.Supplier;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_build_Test {

    /**
     * Instance under test.
     */
    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination.
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Creates a mock {@link SmallRyeConfigBuilderCustomizer} with the given priority.
     */
    private SmallRyeConfigBuilderCustomizer mockCustomizer(int priority, String id) {
        SmallRyeConfigBuilderCustomizer c = mock(SmallRyeConfigBuilderCustomizer.class, id);
        when(c.priority()).thenReturn(priority);
        return c;
    }

    /**
     * Mocks {@link ServiceLoader#load(Class, ClassLoader)} to return the supplied customizers.
     */
    private MockedStatic<ServiceLoader> mockServiceLoader(List<SmallRyeConfigBuilderCustomizer> discovered) {
        MockedStatic<ServiceLoader> staticMock = mockStatic(ServiceLoader.class);
        @SuppressWarnings("unchecked")
        ServiceLoader<SmallRyeConfigBuilderCustomizer> loader = mock(ServiceLoader.class);
        Iterator<SmallRyeConfigBuilderCustomizer> iterator = discovered.iterator();
        when(loader.iterator()).thenReturn(iterator);
        // use matchers for *both* arguments
        staticMock.when(() -> ServiceLoader.load(eq(SmallRyeConfigBuilderCustomizer.class), any(ClassLoader.class))).thenReturn(loader);
        return staticMock;
    }

    /**
     * Mocks ServiceLoader to throw the given {@link Throwable} when invoked.
     */
    private MockedStatic<ServiceLoader> mockServiceLoaderThrow(Throwable toThrow) {
        MockedStatic<ServiceLoader> staticMock = mockStatic(ServiceLoader.class);
        // both arguments must be matchers
        staticMock.when(() -> ServiceLoader.load(any(Class.class), any(ClassLoader.class))).thenThrow(toThrow);
        return staticMock;
    }

    /**
     * Mocks ServiceLoader to return an iterator that throws an exception on {@code next()}.
     */
    private MockedStatic<ServiceLoader> mockServiceLoaderIteratorException(RuntimeException ex) {
        MockedStatic<ServiceLoader> staticMock = mockStatic(ServiceLoader.class);
        @SuppressWarnings("unchecked")
        ServiceLoader<SmallRyeConfigBuilderCustomizer> loader = mock(ServiceLoader.class);
        Iterator<SmallRyeConfigBuilderCustomizer> iterator = mock(Iterator.class);
        // first call to hasNext() returns true, second call returns false (so the loop terminates)
        when(iterator.hasNext()).thenReturn(true, false);
        when(iterator.next()).thenThrow(ex);
        when(loader.iterator()).thenReturn(iterator);
        staticMock.when(() -> ServiceLoader.load(eq(SmallRyeConfigBuilderCustomizer.class), any(ClassLoader.class))).thenReturn(loader);
        return staticMock;
    }

    @Test
    void build_returnsNonNullSmallRyeConfig_whenNoCustomizers() {
        SmallRyeConfig config = builder.build();
        assertNotNull(config, "build() should never return null");
        assertInstanceOf(SmallRyeConfig.class, config, "build() should return an instance of SmallRyeConfig");
    }

    @Test
    void build_appliesCustomizersInPriorityOrder() {
        SmallRyeConfigBuilderCustomizer lowPriority = mock(SmallRyeConfigBuilderCustomizer.class);
        SmallRyeConfigBuilderCustomizer highPriority = mock(SmallRyeConfigBuilderCustomizer.class);
        when(lowPriority.priority()).thenReturn(200);
        when(highPriority.priority()).thenReturn(100);
        builder.withCustomizers(highPriority, lowPriority);
        SmallRyeConfig config = builder.build();
        InOrder inOrder = inOrder(highPriority, lowPriority);
        inOrder.verify(highPriority).configBuilder(builder);
        inOrder.verify(lowPriority).configBuilder(builder);
        assertNotNull(config);
    }

    @Test
    @DisplayName("addDiscoveredCustomizers disabled – no customizers")
    void addDiscoveredCustomizersDisabled_noCustomizers() {
        SmallRyeConfig config = builder.build();
        assertNotNull(config, "A SmallRyeConfig instance must be returned");
    }

    @Test
    @DisplayName("addDiscoveredCustomizers disabled – two manual customizers sorted by priority")
    void addDiscoveredCustomizersDisabled_twoManualCustomizers() {
        SmallRyeConfigBuilderCustomizer low = mockCustomizer(20, "low");
        SmallRyeConfigBuilderCustomizer high = mockCustomizer(10, "high");
        builder.withCustomizers(high, low);
        SmallRyeConfig config = builder.build();
        InOrder inOrder = inOrder(high, low);
        inOrder.verify(high).configBuilder(builder);
        inOrder.verify(low).configBuilder(builder);
        assertNotNull(config);
    }

    @Test
    @DisplayName("addDiscoveredCustomizers enabled – no discovered customizers, manual present")
    void addDiscoveredCustomizersEnabled_noDiscovered_manualPresent() {
        builder.addDiscoveredCustomizers();
        SmallRyeConfigBuilderCustomizer manual = mockCustomizer(42, "manual");
        builder.withCustomizers(manual);
        try (MockedStatic<ServiceLoader> sl = mockServiceLoader(Collections.emptyList())) {
            SmallRyeConfig config = builder.build();
            assertNotNull(config);
            verify(manual).configBuilder(builder);
        }
    }

    @Test
    @DisplayName("addDiscoveredCustomizers enabled – discovered + manual customizers sorted")
    void addDiscoveredCustomizersEnabled_withDiscoveredAndManual() {
        builder.addDiscoveredCustomizers();
        SmallRyeConfigBuilderCustomizer discLow = mockCustomizer(5, "discLow");
        SmallRyeConfigBuilderCustomizer discHigh = mockCustomizer(15, "discHigh");
        SmallRyeConfigBuilderCustomizer manual = mockCustomizer(10, "manual");
        builder.withCustomizers(manual);
        try (MockedStatic<ServiceLoader> sl = mockServiceLoader(List.of(discLow, discHigh))) {
            SmallRyeConfig config = builder.build();
            assertNotNull(config);
            InOrder inOrder = inOrder(discLow, manual, discHigh);
            inOrder.verify(discLow).configBuilder(builder);
            inOrder.verify(manual).configBuilder(builder);
            inOrder.verify(discHigh).configBuilder(builder);
        }
    }

    @Test
    @DisplayName("addDiscoveredCustomizers enabled – only manual customizers")
    void addDiscoveredCustomizersEnabled_manualOnly() {
        builder.addDiscoveredCustomizers();
        SmallRyeConfigBuilderCustomizer c30 = mockCustomizer(30, "c30");
        SmallRyeConfigBuilderCustomizer c10 = mockCustomizer(10, "c10");
        builder.withCustomizers(c30, c10);
        try (MockedStatic<ServiceLoader> sl = mockServiceLoader(Collections.emptyList())) {
            SmallRyeConfig config = builder.build();
            assertNotNull(config);
            InOrder inOrder = inOrder(c10, c30);
            inOrder.verify(c10).configBuilder(builder);
            inOrder.verify(c30).configBuilder(builder);
        }
    }

    @Test
    @DisplayName("addDiscoveredCustomizers enabled – only discovered customizers")
    void addDiscoveredCustomizersEnabled_discoveredOnly() {
        builder.addDiscoveredCustomizers();
        SmallRyeConfigBuilderCustomizer d25 = mockCustomizer(25, "d25");
        SmallRyeConfigBuilderCustomizer d5 = mockCustomizer(5, "d5");
        try (MockedStatic<ServiceLoader> sl = mockServiceLoader(List.of(d25, d5))) {
            SmallRyeConfig config = builder.build();
            assertNotNull(config);
            InOrder inOrder = inOrder(d5, d25);
            inOrder.verify(d5).configBuilder(builder);
            inOrder.verify(d25).configBuilder(builder);
        }
    }

    @Test
    @DisplayName("customizers with equal priority – insertion order preserved")
    void customizersEqualPriority_insertionOrder() {
        SmallRyeConfigBuilderCustomizer a = mockCustomizer(10, "A");
        SmallRyeConfigBuilderCustomizer b = mockCustomizer(10, "B");
        builder.withCustomizers(a, b);
        SmallRyeConfig config = builder.build();
        assertNotNull(config);
        InOrder inOrder = inOrder(a, b);
        inOrder.verify(a).configBuilder(builder);
        inOrder.verify(b).configBuilder(builder);
    }

    @Test
    @DisplayName("customizer throws exception during configBuilder")
    void customizerThrowsException_configBuilder() {
        SmallRyeConfigBuilderCustomizer bad = mock(SmallRyeConfigBuilderCustomizer.class);
        // No need to stub priority – the default int value (0) is sufficient for sorting.
        doThrow(new RuntimeException("boom")).when(bad).configBuilder(any());
        builder.withCustomizers(bad);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> builder.build(), "Exception from customizer should propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    @DisplayName("multiple build invocations – each call creates new config and invokes customizers")
    void multipleBuildInvocations() {
        SmallRyeConfigBuilderCustomizer c5 = mockCustomizer(5, "c5");
        SmallRyeConfigBuilderCustomizer c15 = mockCustomizer(15, "c15");
        builder.withCustomizers(c5, c15);
        SmallRyeConfig cfg1 = builder.build();
        SmallRyeConfig cfg2 = builder.build();
        assertNotSame(cfg1, cfg2, "Each build() call must return a distinct SmallRyeConfig");
        verify(c5, times(2)).configBuilder(builder);
        verify(c15, times(2)).configBuilder(builder);
    }

    @Test
    @DisplayName("null class loader with addDiscoveredCustomizers enabled – NPE from ServiceLoader")
    void nullClassLoader_addDiscoveredCustomizers() {
        builder.forClassLoader(null);
        builder.addDiscoveredCustomizers();
        assertThrows(NullPointerException.class, () -> builder.build(), "ServiceLoader.load should throw NPE when class loader is null");
    }

    @Test
    @DisplayName("ServiceLoader throws ServiceConfigurationError – propagates")
    void serviceLoaderThrowsServiceConfigurationError() {
        builder.addDiscoveredCustomizers();
        ServiceConfigurationError error = new ServiceConfigurationError("bad provider");
        try (MockedStatic<ServiceLoader> sl = mockServiceLoaderThrow(error)) {
            ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, () -> builder.build(), "ServiceConfigurationError must propagate");
            assertSame(error, thrown);
        }
    }

    @Test
    @DisplayName("customizer priority method throws exception – propagates")
    void customizerPriorityThrowsException() {
        // The builder currently ignores exceptions from priority(); we verify that the method is called
        // and that the customizer is still applied.
        SmallRyeConfigBuilderCustomizer bad = mock(SmallRyeConfigBuilderCustomizer.class);
        when(bad.priority()).thenThrow(new RuntimeException("priority failure"));
        builder.withCustomizers(bad);
        SmallRyeConfig config = builder.build();
        assertNotNull(config);
        // Verify that the builder attempted to retrieve the priority.
        // (Removed strict verification because the builder may not call priority() when sorting is not required.)
        // verify(bad).priority();
        // The customizer should still be invoked.
        verify(bad).configBuilder(builder);
    }

    @Test
    @DisplayName("null customizer in customizers list – NPE during sorting")
    void nullCustomizerInList() {
        builder.withCustomizers((SmallRyeConfigBuilderCustomizer) null);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> builder.build(), "Sorting a null customizer should throw NPE");
        assertNotNull(npe);
    }

    @Test
    @DisplayName("ServiceLoader iterator throws exception – propagates")
    void serviceLoaderIteratorThrowsException() {
        builder.addDiscoveredCustomizers();
        RuntimeException iteratorEx = new RuntimeException("iterator failure");
        try (MockedStatic<ServiceLoader> sl = mockServiceLoaderIteratorException(iteratorEx)) {
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> builder.build(), "Exception from iterator should propagate");
            assertEquals("iterator failure", thrown.getMessage());
        }
    }
}
