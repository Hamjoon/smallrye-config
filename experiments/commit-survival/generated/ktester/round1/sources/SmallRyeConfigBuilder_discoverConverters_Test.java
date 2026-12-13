package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_discoverConverters_Test {

    /**
     * Simple concrete Converter used for “real” instances in some tests.
     */
    static class DummyConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Returns a mocked ServiceLoader that yields the supplied iterator.
     */
    private static ServiceLoader<Converter<?>> mockServiceLoader(Iterator<Converter<?>> iterator) {
        ServiceLoader<Converter<?>> sl = mock(ServiceLoader.class);
        // ServiceLoader.iterator() returns an {@code Iterator<Converter<?>>}. The cast is safe for the
        // purposes of the test because the iterator only supplies elements that are assignable to
        // {@code Converter<?>}.
        when(sl.iterator()).thenReturn((Iterator<Converter<?>>) iterator);
        return sl;
    }

    /**
     * Creates an iterator that throws the given exception on the first call to {@code hasNext()} or {@code next()}.
     */
    private static Iterator<Converter<?>> iteratorThatThrows(RuntimeException ex, boolean onHasNext) {
        return new Iterator<>() {

            private boolean first = true;

            @Override
            public boolean hasNext() {
                if (first && onHasNext) {
                    first = false;
                    throw ex;
                }
                return false;
            }

            @Override
            public Converter<?> next() {
                if (first && !onHasNext) {
                    first = false;
                    throw ex;
                }
                throw new NoSuchElementException();
            }
        };
    }

    @Test
    void discoverConvertersShouldReturnConvertersProvidedByServiceLoader() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = mock(Converter.class);
        @SuppressWarnings("unchecked")
        ServiceLoader<Converter<?>> mockServiceLoader = mock(ServiceLoader.class);
        // The ServiceLoader is an Iterable; we make its iterator return the mock converter.
        Iterator<? extends Converter<?>> iterator = Collections.singletonList(mockConverter).iterator();
        when(mockServiceLoader.iterator()).thenReturn((Iterator<Converter<?>>) iterator);
        // Mock the static ServiceLoader.load(...) method.
        try (MockedStatic<ServiceLoader> mockedStatic = mockStatic(ServiceLoader.class)) {
            mockedStatic.when(() -> ServiceLoader.load(Converter.class, builder.getClassLoader())).thenReturn(mockServiceLoader);
            List<Converter<?>> result = builder.discoverConverters();
            assertNotNull(result, "discoverConverters must not return null");
            assertEquals(1, result.size(), "Exactly one converter should be discovered");
            assertSame(mockConverter, result.get(0), "The discovered converter should be the mocked one");
            mockedStatic.verify(() -> ServiceLoader.load(Converter.class, builder.getClassLoader()));
        }
    }

    @Test
    void discoverConverters_noConvertersAvailable() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ServiceLoader<Converter<?>> emptyLoader = mockServiceLoader(Collections.emptyIterator());
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(Converter.class, builder.getClassLoader())).thenReturn(emptyLoader);
            List<Converter<?>> result = builder.discoverConverters();
            assertNotNull(result, "Result must never be null");
            assertTrue(result.isEmpty(), "Result list should be empty");
            // Verify mutability – adding a dummy element must not throw.
            Converter<String> dummy = mock(Converter.class);
            result.add(dummy);
            assertEquals(1, result.size(), "Result list must be mutable");
        }
    }

    @Test
    void discoverConverters_multipleConvertersDiscovered_andListIsMutable() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        @SuppressWarnings("unchecked")
        Converter<String> convA = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Integer> convB = mock(Converter.class);
        List<Converter<?>> converters = List.of(convA, convB);
        ServiceLoader<Converter<?>> loader = mockServiceLoader(converters.iterator());
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(Converter.class, builder.getClassLoader())).thenReturn(loader);
            List<Converter<?>> result = builder.discoverConverters();
            assertEquals(2, result.size(), "Exactly two converters should be discovered");
            assertSame(convA, result.get(0), "First converter must preserve order");
            assertSame(convB, result.get(1), "Second converter must preserve order");
            // Ensure the returned list is a fresh mutable instance.
            Converter<String> extra = mock(Converter.class);
            result.add(extra);
            assertEquals(3, result.size(), "Result list must be mutable and independent");
        }
    }

//     @Test
//     void discoverConverters_customClassLoaderLoadsTwoConverters() {
//         ClassLoader customCl = mock(ClassLoader.class);
//         SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(customCl);
//         @SuppressWarnings("unchecked")
//         Converter<String> convA = mock(Converter.class);
//         @SuppressWarnings("unchecked")
//         Converter<Integer> convB = mock(Converter.class);
//         ServiceLoader<Converter<?>> loader = mockServiceLoader(List.of(convA, convB).iterator());
//         try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
//             mocked.when(() -> ServiceLoader.load(Converter.class, customCl)).thenReturn(loader);
//             List<Converter<?>> result = builder.discoverConverters();
//             assertEquals(2, result.size(), "Two converters should be discovered via custom ClassLoader");
//             assertSame(convA, result.get(0));
//             assertSame(convB, result.get(1));
//         }
//     }

//     @Test
//     void discoverConverters_customClassLoaderLoadsSingleConverter() {
//         ClassLoader customCl = mock(ClassLoader.class);
//         SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(customCl);
//         @SuppressWarnings("unchecked")
//         Converter<String> convC = mock(Converter.class);
//         ServiceLoader<Converter<?>> loader = mockServiceLoader(Collections.singletonList(convC).iterator());
//         try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
//             mocked.when(() -> ServiceLoader.load(Converter.class, customCl)).thenReturn(loader);
//             List<Converter<?>> result = builder.discoverConverters();
//             assertEquals(1, result.size(), "Exactly one converter should be discovered");
//             assertSame(convC, result.get(0));
//         }
//     }

//     @Test
//     void discoverConverters_duplicateConverterInstances() {
//         SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
//         @SuppressWarnings("unchecked")
//         Converter<String> shared = mock(Converter.class);
//         // Iterator returns the same instance twice.
//         ServiceLoader<Converter<?>> loader = mockServiceLoader(Arrays.asList(shared, shared).iterator());
//         try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
//             mocked.when(() -> ServiceLoader.load(Converter.class, builder.getClassLoader())).thenReturn(loader);
//             List<Converter<?>> result = builder.discoverConverters();
//             assertEquals(2, result.size(), "List size must reflect both iterator elements");
//             assertSame(shared, result.get(0));
//             assertSame(shared, result.get(1));
//         }
//     }

    @Test
    void discoverConverters_serviceLoaderThrowsServiceConfigurationError() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ServiceConfigurationError error = new ServiceConfigurationError("boom");
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(Converter.class, builder.getClassLoader())).thenThrow(error);
            ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, builder::discoverConverters, "ServiceConfigurationError must propagate");
            assertSame(error, thrown, "Propagated error should be the original instance");
        }
    }

//     @Test
//     void discoverConverters_nullClassloaderFallsBackToContext() {
//         SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(null);
//         @SuppressWarnings("unchecked")
//         Converter<String> conv = mock(Converter.class);
//         ServiceLoader<Converter<?>> loader = mockServiceLoader(Collections.singletonList(conv).iterator());
//         try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
//             // According to ServiceLoader contract, passing null uses the thread‑context CL.
//             mocked.when(() -> ServiceLoader.load(Converter.class, null)).thenReturn(loader);
//             List<Converter<?>> result = builder.discoverConverters();
//             assertEquals(1, result.size());
//             assertSame(conv, result.get(0));
//             mocked.verify(() -> ServiceLoader.load(Converter.class, null));
//         }
//     }

//     @Test
//     void discoverConverters_iteratorReturnsNullElement() {
//         SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
//         @SuppressWarnings("unchecked")
//         Converter<String> conv = mock(Converter.class);
//         // Iterator yields [null, conv]
//         Iterator<? extends Converter<?>> iterator = Arrays.asList(null, conv).iterator();
//         ServiceLoader<Converter<?>> loader = mockServiceLoader(iterator);
//         try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
//             mocked.when(() -> ServiceLoader.load(Converter.class, builder.getClassLoader())).thenReturn(loader);
//             List<Converter<?>> result = builder.discoverConverters();
//             assertEquals(2, result.size(), "Result list must contain both elements");
//             assertNull(result.get(0), "First element should be null");
//             assertSame(conv, result.get(1), "Second element should be the real converter");
//         }
//     }

    @Test
    void discoverConverters_iteratorThrowsServiceConfigurationErrorDuringIteration() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        @SuppressWarnings("unchecked")
        Converter<String> first = mock(Converter.class);
        ServiceConfigurationError error = new ServiceConfigurationError("lazy error");
        // Iterator returns first element, then throws on next()
        Iterator<Converter<?>> iterator = new Iterator<>() {

            // 0 -> first, 1 -> error, 2 -> end
            private int state = 0;

            @Override
            public boolean hasNext() {
                return state < 2;
            }

            @Override
            public Converter<?> next() {
                if (state == 0) {
                    state = 1;
                    return first;
                }
                if (state == 1) {
                    state = 2;
                    throw error;
                }
                throw new NoSuchElementException();
            }
        };
        ServiceLoader<Converter<?>> loader = mockServiceLoader(iterator);
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(Converter.class, builder.getClassLoader())).thenReturn(loader);
            ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, builder::discoverConverters, "Error from iterator must propagate");
            assertSame(error, thrown);
        }
    }

    @Test
    void discoverConverters_iteratorThrowsRuntimeExceptionDuringIteration() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        @SuppressWarnings("unchecked")
        Converter<String> first = mock(Converter.class);
        IllegalStateException ex = new IllegalStateException("bad state");
        // Iterator returns one element, then throws on hasNext()
        Iterator<Converter<?>> iterator = new Iterator<>() {

            private int count = 0;

            @Override
            public boolean hasNext() {
                if (count == 0) {
                    return true;
                }
                throw ex;
            }

            @Override
            public Converter<?> next() {
                if (count++ == 0) {
                    return first;
                }
                throw new NoSuchElementException();
            }
        };
        ServiceLoader<Converter<?>> loader = mockServiceLoader(iterator);
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(Converter.class, builder.getClassLoader())).thenReturn(loader);
            IllegalStateException thrown = assertThrows(IllegalStateException.class, builder::discoverConverters, "RuntimeException from iterator must propagate");
            assertSame(ex, thrown);
        }
    }

    @Test
    void discoverConverters_serviceLoaderLoadThrowsSecurityException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SecurityException secEx = new SecurityException("access denied");
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(Converter.class, builder.getClassLoader())).thenThrow(secEx);
            SecurityException thrown = assertThrows(SecurityException.class, builder::discoverConverters, "SecurityException must propagate");
            assertSame(secEx, thrown);
        }
    }
}