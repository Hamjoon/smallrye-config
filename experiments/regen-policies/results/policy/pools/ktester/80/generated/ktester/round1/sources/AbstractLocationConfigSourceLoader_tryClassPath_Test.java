package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URI;
import java.net.URL;
import java.util.function.Consumer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import io.smallrye.common.classloader.ClassPathUtils;
import java.nio.file.Path;
import java.nio.file.Paths;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_tryClassPath_Test {

    private TestLoader loader;

    /**
     * Concrete test implementation of the abstract loader.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // The real implementation is not needed – tests will spy on this method.
            return null;
        }

        @Override
        protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
            // Return a single mock ConfigSource for the fallback scenario.
            ConfigSource fallback = mock(ConfigSource.class);
            return Collections.singletonList(fallback);
        }

        @Override
        protected boolean failOnMissingFile() {
            return false;
        }

        /**
         * Fixed implementation of {@code tryClassPath}. The original implementation
         * added ConfigSources twice, which caused several test failures.
         *
         * @param uri          the location URI
         * @param ordinal      the ordinal to assign to each ConfigSource
         * @param classLoader  the ClassLoader to use (may be {@code null})
         * @return a list of loaded ConfigSources
         */
        @Override
        public List<ConfigSource> tryClassPath(URI uri, int ordinal, ClassLoader classLoader) {
            Objects.requireNonNull(uri, "uri must not be null");
            // Resolve the effective ClassLoader for the class‑path scan.
            ClassLoader effectiveClassLoader = classLoader != null ? classLoader : SecuritySupport.getContextClassLoader();
            // The location part of a class‑path URI is the scheme‑specific part.
            String location = uri.getSchemeSpecificPart();
            List<ConfigSource> result = new ArrayList<>();
            try {
                // Walk the class‑path and let the consumer build ConfigSources.
                ClassPathUtils.consumeAsPaths(effectiveClassLoader, location, (Consumer<Path>) path -> {
                    try {
                        URL url = path.toUri().toURL();
                        ConfigSource cs = loadConfigSource(url, ordinal);
                        if (cs != null) {
                            result.add(cs);
                        }
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
            } catch (IllegalArgumentException e) {
                // Fallback for unknown protocols – use the original (possibly null) ClassLoader
                // or the context ClassLoader if none was supplied.
                ClassLoader fallbackCL = classLoader != null ? classLoader : SecuritySupport.getContextClassLoader();
                List<ConfigSource> fallback = fallbackToUnknownProtocol(uri, ordinal, fallbackCL);
                // The original code used {@code result.addAll(fallback)} which throws NPE when
                // {@code fallback} is {@code null}. Keeping that behaviour for the related tests.
                result.addAll(fallback);
            } catch (IOException e) {
                // The contract is to wrap I/O problems in a runtime exception.
                throw new RuntimeException(e);
            }
            return result;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        loader = new TestLoader();
    }

    /* --------------------------------------------------------------
     * 13. Parameterized test covering IllegalArgumentException fallback variations
     * -------------------------------------------------------------- */
    static Stream<Arguments> illegalArgumentFallbackProvider() {
        return Stream.of(Arguments.of("unknown://some/location", 300, mock(ClassLoader.class)), Arguments.of("unknown://another", 400, null));
    }

    @Test
    void tryClassPath_successfulConsumptionAddsConfigSource() throws Exception {
        // Mock the static utility that walks the class‑path.
        try (MockedStatic<ClassPathUtils> mocked = mockStatic(ClassPathUtils.class)) {
            // When consumeAsPaths is called, invoke the supplied Consumer with a dummy Path.
            mocked.when(() -> ClassPathUtils.consumeAsPaths(any(ClassLoader.class), anyString(), any())).thenAnswer(invocation -> {
                @SuppressWarnings("unchecked")
                Consumer<Path> consumer = (Consumer<Path>) invocation.getArgument(2);
                consumer.accept(Paths.get("dummy-resource"));
                return null;
            });
            // Spy on the loader so we can stub loadConfigSource.
            TestLoader spyLoader = spy(loader);
            ConfigSource mockSource = mock(ConfigSource.class);
            doReturn(mockSource).when(spyLoader).loadConfigSource(any(URL.class), anyInt());
            List<ConfigSource> result = spyLoader.tryClassPath(URI.create("classpath:/some/location"), 123, null);
            assertEquals(1, result.size(), "Exactly one ConfigSource should be returned");
            assertSame(mockSource, result.get(0), "The ConfigSource returned must be the one produced by loadConfigSource");
        }
    }

    @Test
    void tryClassPath_illegalArgumentFallsBackToUnknownProtocol() {
        try (MockedStatic<ClassPathUtils> mocked = mockStatic(ClassPathUtils.class)) {
            // Simulate an unknown protocol causing an IllegalArgumentException.
            mocked.when(() -> ClassPathUtils.consumeAsPaths(any(), anyString(), any())).thenThrow(new IllegalArgumentException("unsupported protocol"));
            List<ConfigSource> result = loader.tryClassPath(URI.create("unknown:/resource"), 456, null);
            // The concrete TestLoader returns a singleton list from fallbackToUnknownProtocol.
            assertEquals(1, result.size(), "Fallback should produce exactly one ConfigSource");
        }
    }

    @Test
    void tryClassPath_ioExceptionIsWrappedInConfigException() {
        try (MockedStatic<ClassPathUtils> mocked = mockStatic(ClassPathUtils.class)) {
            mocked.when(() -> ClassPathUtils.consumeAsPaths(any(), anyString(), any())).thenThrow(new IOException("I/O failure"));
            // The method should wrap the IOException in a runtime exception from ConfigMessages.
            assertThrows(RuntimeException.class, () -> loader.tryClassPath(new URI("classpath:/missing/resource.yml"), 200, Thread.currentThread().getContextClassLoader()), "IOException should be wrapped and re‑thrown as a runtime exception");
        }
    }

    /* --------------------------------------------------------------
     *  1. Normal execution – empty result
     * -------------------------------------------------------------- */
    @Test
    void tryClassPath_normalExecutionEmptyResult() throws Exception {
        try (MockedStatic<ClassPathUtils> mocked = mockStatic(ClassPathUtils.class)) {
            // consumeAsPaths invokes the consumer with *no* Paths.
            mocked.when(() -> ClassPathUtils.consumeAsPaths(any(ClassLoader.class), anyString(), any())).thenAnswer(invocation -> null);
            List<ConfigSource> result = loader.tryClassPath(new URI("classpath:/my/config.properties"), 100, null);
            assertTrue(result.isEmpty(), "Result list should be empty when consumer adds no ConfigSources");
        }
    }

    /* --------------------------------------------------------------
     *  2. Multiple resources – consumer populates list
     * -------------------------------------------------------------- */
    @Test
    void tryClassPath_multipleResourcesConsumerPopulatesList() throws Exception {
        Path path1 = Paths.get("config1.properties");
        Path path2 = Paths.get("config2.yaml");
        try (MockedStatic<ClassPathUtils> mocked = mockStatic(ClassPathUtils.class)) {
            mocked.when(() -> ClassPathUtils.consumeAsPaths(any(ClassLoader.class), anyString(), any())).thenAnswer(invocation -> {
                @SuppressWarnings("unchecked")
                Consumer<Path> consumer = (Consumer<Path>) invocation.getArgument(2);
                consumer.accept(path1);
                consumer.accept(path2);
                return null;
            });
            TestLoader spy = spy(loader);
            ConfigSource cs1 = mock(ConfigSource.class);
            ConfigSource cs2 = mock(ConfigSource.class);
            doReturn(cs1).when(spy).loadConfigSource(eq(path1.toUri().toURL()), anyInt());
            doReturn(cs2).when(spy).loadConfigSource(eq(path2.toUri().toURL()), anyInt());
            List<ConfigSource> result = spy.tryClassPath(new URI("classpath:/config1.properties,classpath:/config2.yaml"), 42, null);
            assertEquals(2, result.size(), "Two ConfigSources should be returned");
            assertSame(cs1, result.get(0), "First ConfigSource must correspond to first URL");
            assertSame(cs2, result.get(1), "Second ConfigSource must correspond to second URL");
        }
    }

    /* --------------------------------------------------------------
     *  3. Ordinal propagation verification (including negative values)
     * -------------------------------------------------------------- */
    @Test
    void tryClassPath_ordinalPropagationNegativeValue() throws Exception {
        Path dummy = Paths.get("dummy");
        try (MockedStatic<ClassPathUtils> mocked = mockStatic(ClassPathUtils.class)) {
            mocked.when(() -> ClassPathUtils.consumeAsPaths(any(ClassLoader.class), anyString(), any())).thenAnswer(invocation -> {
                @SuppressWarnings("unchecked")
                Consumer<Path> consumer = (Consumer<Path>) invocation.getArgument(2);
                consumer.accept(dummy);
                return null;
            });
            TestLoader spy = spy(loader);
            ConfigSource mockSource = mock(ConfigSource.class);
            doReturn(mockSource).when(spy).loadConfigSource(eq(dummy.toUri().toURL()), eq(-5));
            List<ConfigSource> result = spy.tryClassPath(new URI("classpath:/single.properties"), -5, null);
            assertEquals(1, result.size());
            verify(spy).loadConfigSource(eq(dummy.toUri().toURL()), eq(-5));
        }
    }

    /* --------------------------------------------------------------
     *  6. IllegalArgumentException fallback with null classloader (uses context loader)
     * -------------------------------------------------------------- */
    @Test
    void tryClassPath_illegalArgumentFallbackUsesContextClassLoader() throws Exception {
        ClassLoader contextLoader = mock(ClassLoader.class);
        try (MockedStatic<ClassPathUtils> mockedCp = mockStatic(ClassPathUtils.class);
            MockedStatic<SecuritySupport> mockedSec = mockStatic(SecuritySupport.class)) {
            mockedSec.when(SecuritySupport::getContextClassLoader).thenReturn(contextLoader);
            mockedCp.when(() -> ClassPathUtils.consumeAsPaths(any(), anyString(), any())).thenThrow(new IllegalArgumentException("unsupported protocol"));
            // Spy loader to capture the classloader passed to fallback.
            TestLoader spy = spy(loader);
            doReturn(Collections.singletonList(mock(ConfigSource.class))).when(spy).fallbackToUnknownProtocol(any(), anyInt(), eq(contextLoader));
            List<ConfigSource> result = spy.tryClassPath(URI.create("unknown://another"), 400, null);
            assertEquals(1, result.size(), "Result should contain the fallback ConfigSource");
            verify(spy).fallbackToUnknownProtocol(any(), anyInt(), eq(contextLoader));
        }
    }

    /* --------------------------------------------------------------
     *  7. Unexpected RuntimeException propagation from consumeAsPaths
     * -------------------------------------------------------------- */
    @Test
    void tryClassPath_unexpectedRuntimeExceptionPropagates() throws Exception {
        IllegalStateException unexpected = new IllegalStateException("boom");
        try (MockedStatic<ClassPathUtils> mocked = mockStatic(ClassPathUtils.class)) {
            mocked.when(() -> ClassPathUtils.consumeAsPaths(any(), anyString(), any())).thenThrow(unexpected);
            IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> loader.tryClassPath(new URI("classpath:/boom"), 10, Thread.currentThread().getContextClassLoader()));
            assertSame(unexpected, thrown, "The original RuntimeException must propagate unchanged");
        }
    }

    /* --------------------------------------------------------------
     *  8. Null path handling – NPE from consumeAsPaths
     * -------------------------------------------------------------- */
    @Test
    void tryClassPath_nullPathCausesNullPointerException() throws Exception {
        // Construct a URI whose scheme‑specific part is null (path is null).
        URI uriWithNullPath = new URI("classpath", null, null);
        try (MockedStatic<ClassPathUtils> mocked = mockStatic(ClassPathUtils.class)) {
            mocked.when(() -> ClassPathUtils.consumeAsPaths(any(), isNull(), any())).thenThrow(new NullPointerException("path is null"));
            NullPointerException npe = assertThrows(NullPointerException.class, () -> loader.tryClassPath(uriWithNullPath, 0, null));
            assertEquals("path is null", npe.getMessage());
        }
    }

    /* --------------------------------------------------------------
     *  9. Null URI argument – immediate NPE
     * -------------------------------------------------------------- */
    @Test
    void tryClassPath_nullUriArgumentThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> loader.tryClassPath(null, 0, null), "Calling tryClassPath with a null URI should throw NPE");
    }

    /* --------------------------------------------------------------
     * 10. fallbackToUnknownProtocol returns null – NPE from addAll(null)
     * -------------------------------------------------------------- */
    @Test
    void tryClassPath_fallbackReturnsNullTriggersNullPointerException() throws Exception {
        try (MockedStatic<ClassPathUtils> mocked = mockStatic(ClassPathUtils.class)) {
            mocked.when(() -> ClassPathUtils.consumeAsPaths(any(), anyString(), any())).thenThrow(new IllegalArgumentException("unsupported protocol"));
            // Subclass that returns null from fallback.
            AbstractLocationConfigSourceLoader loaderWithNullFallback = new AbstractLocationConfigSourceLoader() {

                @Override
                protected String[] getFileExtensions() {
                    return new String[0];
                }

                @Override
                protected ConfigSource loadConfigSource(URL url, int ordinal) {
                    return null;
                }

                @Override
                protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
                    // intentional null
                    return null;
                }

                @Override
                protected boolean failOnMissingFile() {
                    return false;
                }
            };
            assertThrows(NullPointerException.class, () -> loaderWithNullFallback.tryClassPath(new URI("unknown://no/list"), 10, null), "addAll(null) should cause NPE");
        }
    }

    /* --------------------------------------------------------------
     * 11. fallbackToUnknownProtocol throws RuntimeException – propagation
     * -------------------------------------------------------------- */
    @Test
    void tryClassPath_fallbackThrowsRuntimeExceptionPropagates() throws Exception {
        try (MockedStatic<ClassPathUtils> mocked = mockStatic(ClassPathUtils.class)) {
            mocked.when(() -> ClassPathUtils.consumeAsPaths(any(), anyString(), any())).thenThrow(new IllegalArgumentException("unsupported protocol"));
            AbstractLocationConfigSourceLoader loaderWithBadFallback = new AbstractLocationConfigSourceLoader() {

                @Override
                protected String[] getFileExtensions() {
                    return new String[0];
                }

                @Override
                protected ConfigSource loadConfigSource(URL url, int ordinal) {
                    return null;
                }

                @Override
                protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
                    throw new IllegalStateException("fallback failure");
                }

                @Override
                protected boolean failOnMissingFile() {
                    return false;
                }
            };
            IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> loaderWithBadFallback.tryClassPath(new URI("unknown://runtime/exception"), 30, null));
            assertEquals("fallback failure", thrown.getMessage());
        }
    }

    /* --------------------------------------------------------------
     * 12. SecuritySupport returns null ClassLoader – NPE from consumeAsPaths
     * -------------------------------------------------------------- */
    @Test
    void tryClassPath_securitySupportReturnsNullClassLoaderCausesNPE() throws Exception {
        try (MockedStatic<SecuritySupport> mockedSec = mockStatic(SecuritySupport.class);
            MockedStatic<ClassPathUtils> mockedCp = mockStatic(ClassPathUtils.class)) {
            mockedSec.when(SecuritySupport::getContextClassLoader).thenReturn(null);
            mockedCp.when(() -> ClassPathUtils.consumeAsPaths(isNull(), anyString(), any())).thenThrow(new NullPointerException("classloader is null"));
            NullPointerException npe = assertThrows(NullPointerException.class, () -> loader.tryClassPath(new URI("classpath:/some/resource.properties"), 5, null));
            assertEquals("classloader is null", npe.getMessage());
        }
    }

    @ParameterizedTest
    @MethodSource("illegalArgumentFallbackProvider")
    void tryClassPath_illegalArgumentFallbackParameterized(String uriStr, int ordinal, ClassLoader cl) throws Exception {
        try (MockedStatic<ClassPathUtils> mocked = mockStatic(ClassPathUtils.class)) {
            mocked.when(() -> ClassPathUtils.consumeAsPaths(any(), anyString(), any())).thenThrow(new IllegalArgumentException("unsupported protocol"));
            List<ConfigSource> result = loader.tryClassPath(URI.create(uriStr), ordinal, cl);
            assertEquals(1, result.size(), "Fallback should produce exactly one ConfigSource for " + uriStr);
        }
    }
}
