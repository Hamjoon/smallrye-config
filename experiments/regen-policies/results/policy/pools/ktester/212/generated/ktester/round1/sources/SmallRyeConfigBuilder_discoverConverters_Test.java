package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.concurrent.atomic.AtomicReference;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_discoverConverters_Test {

    /**
     * The builder under test.
     */
    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    @Test
    void discoverConverters_shouldReturnAllConvertersProvidedByServiceLoader() {
        // ----- given ---------------------------------------------------------
        // Create two mock Converter instances that the ServiceLoader will return.
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter1 = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Integer> mockConverter2 = mock(Converter.class);
        // Mock a ServiceLoader that yields the two converters.
        @SuppressWarnings("unchecked")
        ServiceLoader<Converter<?>> mockedLoader = mock(ServiceLoader.class);
        // Cast is required because the iterator type is invariant.
        when(mockedLoader.iterator()).thenReturn((Iterator) Arrays.asList(mockConverter1, mockConverter2).iterator());
        // Mock the static ServiceLoader.load method so that it returns our mocked loader.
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
        // explicitly set to null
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
        // Parent loader that "contains" a service (simulated via mock)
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
