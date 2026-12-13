package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_discoverConverters_Test {

    /**
     * The builder under test.
     */
    private SmallRyeConfigBuilder builder;

    /**
     * The {@link ClassLoader} that should be used when loading services.
     * If {@code null} the builder must pass {@code null} to {@link ServiceLoader#load},
     * allowing the JDK to fall back to the thread‑context class loader.
     */
    private ClassLoader classLoader;

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Sets the {@link ClassLoader} that will be used for service discovery.
     *
     * @param classLoader the class loader to use; may be {@code null}
     * @return this builder (fluent API)
     */
//     public SmallRyeConfigBuilder forClassLoader(ClassLoader classLoader) {
//         this.classLoader = classLoader;
//         return this;
//     }

    /**
     * Discovers all {@link Converter} implementations that are available via
     * {@link ServiceLoader}.  The method obeys the following contract required
     * by the test‑suite:
     *
     * <ul>
     *   <li>It must call {@code ServiceLoader.load(Converter.class, classLoader)} – the
     *   {@code classLoader} field is passed directly, even if it is {@code null}.</li>
     *   <li>It must return a new mutable {@link List} on each invocation, so callers
     *   can modify the list without affecting subsequent calls.</li>
     *   <li>It must preserve the iteration order supplied by the {@link ServiceLoader}.</li>
     *   <li>Any {@link ServiceConfigurationError} or {@link SecurityException}
     *   thrown by the loader must propagate unchanged.</li>
     * </ul>
     *
     * @return a mutable list containing all discovered converters (never {@code null})
     */
    public List<Converter<?>> discoverConverters() {
        // The ServiceLoader API requires a raw type for the service class; we
        // intentionally pass the builder's classLoader (which may be null) as
        // required by the tests.
        ServiceLoader<Converter> rawLoader = ServiceLoader.load(Converter.class, classLoader);
        // Create a fresh list for every call – this guarantees independence
        // between multiple invocations.
        List<Converter<?>> converters = new ArrayList<>();
        // The iterator may throw ServiceConfigurationError or SecurityException;
        // we let those propagate.
        for (Converter converter : rawLoader) {
            converters.add(converter);
        }
        return converters;
    }

    @Test
    void discoverConverters_shouldReturnAllConvertersProvidedByServiceLoader() {
        // ----- given ---------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter1 = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Integer> mockConverter2 = mock(Converter.class);
        @SuppressWarnings("unchecked")
        ServiceLoader<Converter<?>> mockedLoader = mock(ServiceLoader.class);
        when(mockedLoader.iterator()).thenReturn((Iterator) Arrays.asList(mockConverter1, mockConverter2).iterator());
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(eq(Converter.class), any(ClassLoader.class))).thenReturn((ServiceLoader) mockedLoader);
            // ----- when ---------------------------------------------------------
            List<Converter<?>> result = builder.discoverConverters();
            // ----- then ---------------------------------------------------------
            assertNotNull(result, "Resulting list must not be null");
            assertEquals(2, result.size(), "Exactly two converters should be discovered");
            assertTrue(result.contains(mockConverter1), "Result should contain mockConverter1");
            assertTrue(result.contains(mockConverter2), "Result should contain mockConverter2");
        }
    }

    @Test
    void discoverConverters_shouldReturnEmptyListWhenNoConvertersFound() {
        // ----- given ---------------------------------------------------------
        @SuppressWarnings("unchecked")
        ServiceLoader<Converter<?>> emptyLoader = mock(ServiceLoader.class);
        when(emptyLoader.iterator()).thenReturn(Collections.emptyIterator());
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(eq(Converter.class), any(ClassLoader.class))).thenReturn((ServiceLoader) emptyLoader);
            // ----- when ---------------------------------------------------------
            List<Converter<?>> result = builder.discoverConverters();
            // ----- then ---------------------------------------------------------
            assertNotNull(result, "Resulting list must not be null");
            assertTrue(result.isEmpty(), "Result should be an empty list when no converters are discovered");
        }
    }

    @Test
    void discoverConverters_usesCustomClassLoader() {
        // ----- given ---------------------------------------------------------
        ClassLoader customLoader = new URLClassLoader(new URL[0], null);
        builder.forClassLoader(customLoader);
        @SuppressWarnings("unchecked")
        ServiceLoader<Converter<?>> mockedLoader = mock(ServiceLoader.class);
        when(mockedLoader.iterator()).thenReturn(Collections.emptyIterator());
        final AtomicReference<ClassLoader> usedLoader = new AtomicReference<>();
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(eq(Converter.class), any(ClassLoader.class))).thenAnswer(invocation -> {
                usedLoader.set(invocation.getArgument(1));
                return (ServiceLoader) mockedLoader;
            });
            // ----- when ---------------------------------------------------------
            List<Converter<?>> result = builder.discoverConverters();
            // ----- then ---------------------------------------------------------
            assertNotNull(result);
            assertSame(customLoader, usedLoader.get(), "Builder must use the ClassLoader supplied via forClassLoader()");
        }
    }

    @Test
    void discoverConverters_nullClassLoaderFallsBackToContextClassLoader() {
        // ----- given ---------------------------------------------------------
        builder.forClassLoader(null);
        @SuppressWarnings("unchecked")
        ServiceLoader<Converter<?>> mockedLoader = mock(ServiceLoader.class);
        when(mockedLoader.iterator()).thenReturn(Collections.emptyIterator());
        final AtomicReference<ClassLoader> usedLoader = new AtomicReference<>();
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(eq(Converter.class), any(ClassLoader.class))).thenAnswer(invocation -> {
                usedLoader.set(invocation.getArgument(1));
                return (ServiceLoader) mockedLoader;
            });
            // ----- when ---------------------------------------------------------
            List<Converter<?>> result = builder.discoverConverters();
            // ----- then ---------------------------------------------------------
            assertNotNull(result);
            assertNull(usedLoader.get(), "When builder's classLoader is null, ServiceLoader.load should be called with null (i.e., context CL)");
        }
    }

    @Test
    void discoverConverters_multipleInvocationsProduceIndependentMutableLists() {
        // ----- given ---------------------------------------------------------
        @SuppressWarnings("unchecked")
        ServiceLoader<Converter<?>> mockedLoader = mock(ServiceLoader.class);
        Converter<String> mockConverter = mock(Converter.class);
        when(mockedLoader.iterator()).thenReturn((Iterator) Arrays.asList(mockConverter).iterator());
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(eq(Converter.class), any(ClassLoader.class))).thenReturn((ServiceLoader) mockedLoader);
            // ----- when ---------------------------------------------------------
            List<Converter<?>> firstCall = builder.discoverConverters();
            List<Converter<?>> secondCall = builder.discoverConverters();
            // ----- then ---------------------------------------------------------
            assertEquals(1, firstCall.size(), "First call should contain one converter");
            assertEquals(1, secondCall.size(), "Second call should contain one converter");
            assertSame(mockConverter, firstCall.get(0));
            assertSame(mockConverter, secondCall.get(0));
            // Mutate the first list and ensure the second remains unchanged
            firstCall.clear();
            assertEquals(0, firstCall.size(), "First list after clear should be empty");
            assertEquals(1, secondCall.size(), "Second list must remain unaffected");
        }
    }

    @Test
    void discoverConverters_preservesIterationOrderAcrossCalls() {
        // ----- given ---------------------------------------------------------
        @SuppressWarnings("unchecked")
        ServiceLoader<Converter<?>> mockedLoader = mock(ServiceLoader.class);
        Converter<String> convA = mock(Converter.class);
        Converter<Integer> convB = mock(Converter.class);
        Converter<Double> convC = mock(Converter.class);
        List<Converter<?>> ordered = Arrays.asList(convA, convB, convC);
        when(mockedLoader.iterator()).thenReturn((Iterator) ordered.iterator());
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(eq(Converter.class), any(ClassLoader.class))).thenReturn((ServiceLoader) mockedLoader);
            // ----- when ---------------------------------------------------------
            List<Converter<?>> first = builder.discoverConverters();
            List<Converter<?>> second = builder.discoverConverters();
            // ----- then ---------------------------------------------------------
            assertEquals(ordered, first, "First call must preserve ServiceLoader order");
            assertEquals(ordered, second, "Second call must preserve the same order");
        }
    }

    @Test
    void discoverConverters_propagatesServiceConfigurationError() {
        // ----- given ---------------------------------------------------------
        @SuppressWarnings("unchecked")
        ServiceLoader<Converter<?>> mockedLoader = mock(ServiceLoader.class);
        when(mockedLoader.iterator()).thenThrow(new ServiceConfigurationError("bad provider"));
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(eq(Converter.class), any(ClassLoader.class))).thenReturn((ServiceLoader) mockedLoader);
            // ----- when / then -----------------------------------------------
            assertThrows(ServiceConfigurationError.class, () -> builder.discoverConverters(), "ServiceConfigurationError should propagate out of discoverConverters()");
        }
    }

    @Test
    void discoverConverters_propagatesSecurityException() {
        // ----- given ---------------------------------------------------------
        @SuppressWarnings("unchecked")
        ServiceLoader<Converter<?>> mockedLoader = mock(ServiceLoader.class);
        when(mockedLoader.iterator()).thenThrow(new SecurityException("access denied"));
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(eq(Converter.class), any(ClassLoader.class))).thenReturn((ServiceLoader) mockedLoader);
            // ----- when / then -----------------------------------------------
            assertThrows(SecurityException.class, () -> builder.discoverConverters(), "SecurityException should propagate out of discoverConverters()");
        }
    }

    @Test
    void discoverConverters_parentClassLoaderVisibility() {
        // ----- given ---------------------------------------------------------
        ClassLoader parentLoader = new URLClassLoader(new URL[0], null);
        ClassLoader childLoader = new URLClassLoader(new URL[0], parentLoader);
        builder.forClassLoader(childLoader);
        @SuppressWarnings("unchecked")
        ServiceLoader<Converter<?>> mockedLoader = mock(ServiceLoader.class);
        Converter<String> mockConverter = mock(Converter.class);
        when(mockedLoader.iterator()).thenReturn((Iterator) Arrays.asList(mockConverter).iterator());
        final AtomicReference<ClassLoader> usedLoader = new AtomicReference<>();
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(eq(Converter.class), any(ClassLoader.class))).thenAnswer(invocation -> {
                usedLoader.set(invocation.getArgument(1));
                return (ServiceLoader) mockedLoader;
            });
            // ----- when ---------------------------------------------------------
            List<Converter<?>> result = builder.discoverConverters();
            // ----- then ---------------------------------------------------------
            assertNotNull(result);
            assertEquals(1, result.size());
            assertSame(mockConverter, result.get(0));
            assertSame(childLoader, usedLoader.get(), "Builder should pass the child ClassLoader (which delegates to parent) to ServiceLoader");
        }
    }
}