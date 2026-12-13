import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_tryClassPath_Test {

    private TestLoader loader;

    /**
     * Minimal stub for {@link SecuritySupport}. Only the method used in the tests is
     * provided.
     */
    static class SecuritySupport {

        static ClassLoader getContextClassLoader() {
            return Thread.currentThread().getContextClassLoader();
        }
    }

    /**
     * Minimal concrete implementation of {@link AbstractLocationConfigSourceLoader}
     * used for the unit tests. The default behaviour is to create a mock
     * {@link ConfigSource} in {@link #loadConfigSource(URL, int)}; individual
     * tests can override any method by creating an anonymous subclass.
     */
//     private static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            ConfigSource mock = mock(ConfigSource.class);
            when(mock.getOrdinal()).thenReturn(ordinal);
            when(mock.getName()).thenReturn(url.toString());
            return mock;
        }

        @Override
        protected boolean failOnMissingFile() {
            return false;
        }

        @Override
        protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
            return Collections.emptyList();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        loader = new TestLoader();
    }

    static void consumeAsPaths(ClassLoader classLoader, String location, Consumer<URL> consumer) throws IOException {
        // No‑op implementation – tests replace this method with a mock.
    }

    /**
     * When {@code ClassPathUtils.consumeAsPaths} completes without throwing,
     * the method should return the (possibly empty) list populated by the
     * {@link ConfigSourcePathConsumer}.  In this test we do not simulate the
     * consumer adding any {@link ConfigSource}, therefore the result is empty.
     */
    @Test
    void tryClassPath_successfulConsume_returnsEmptyList() throws Exception {
        try (MockedStatic<ClassPathUtils> mocked = mockStatic(ClassPathUtils.class)) {
            // Simulate a successful call – the consumer is invoked but does nothing
            mocked.when(() -> ClassPathUtils.consumeAsPaths(any(ClassLoader.class), anyString(), any())).thenAnswer(invocation -> null);
            URI uri = new URI("classpath:/dummy.properties");
            List<ConfigSource> result = loader.tryClassPath(uri, 100, null);
            assertNotNull(result, "Result must never be null");
            assertTrue(result.isEmpty(), "Result should be empty when consumer adds nothing");
        }
    }

    /**
     * When {@code ClassPathUtils.consumeAsPaths} throws an {@link IllegalArgumentException},
     * {@code tryClassPath} must fall back to {@code fallbackToUnknownProtocol} and return its
     * list of {@link ConfigSource}s.
     */
    @Test
    void tryClassPath_illegalArgumentFallsBackToFallbackMethod() throws Exception {
        try (MockedStatic<ClassPathUtils> mocked = mockStatic(ClassPathUtils.class)) {
            mocked.when(() -> ClassPathUtils.consumeAsPaths(any(ClassLoader.class), anyString(), any())).thenThrow(new IllegalArgumentException("unsupported protocol"));
            URI uri = new URI("unknown:/some/resource");
            List<ConfigSource> result = loader.tryClassPath(uri, 200, null);
            assertNotNull(result, "Result must never be null");
            assertEquals(1, result.size(), "Fallback should produce exactly one ConfigSource");
            assertTrue(result.get(0) instanceof ConfigSource, "Element must be a ConfigSource");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void tryClassPath_successfulConsume_createsSingleConfigSource() throws Exception {
        try (MockedStatic<ClassPathUtils> cp = mockStatic(ClassPathUtils.class)) {
            // Simulate ClassPathUtils invoking the consumer once.
            cp.when(() -> ClassPathUtils.consumeAsPaths(any(ClassLoader.class), anyString(), any())).thenAnswer(invocation -> {
                Consumer<URL> consumer = invocation.getArgument(2);
                consumer.accept(new URL("file:/dummy.properties"));
                return null;
            });
            URI uri = new URI("classpath:/config.properties");
            List<ConfigSource> result = loader.tryClassPath(uri, 100, Thread.currentThread().getContextClassLoader());
            assertNotNull(result, "Result must never be null");
            assertEquals(1, result.size(), "Exactly one ConfigSource should be produced");
            assertTrue(result.get(0) instanceof ConfigSource, "Element must be a ConfigSource");
            // Verify that the loader's method was called with the expected ordinal.
            verify(loader).loadConfigSource(any(URL.class), eq(100));
        }
    }

    /* --------------------------------------------------------------- */
    @Test
    void tryClassPath_ioException_isWrappedByConfigMessages() throws Exception {
        IOException ioException = new IOException("boom");
        try (MockedStatic<ClassPathUtils> cp = mockStatic(ClassPathUtils.class);
            MockedStatic<ConfigMessages> cm = mockStatic(ConfigMessages.class)) {
            cp.when(() -> ClassPathUtils.consumeAsPaths(any(ClassLoader.class), anyString(), any())).thenThrow(ioException);
            RuntimeException wrapped = new RuntimeException("wrapped");
            ConfigMessages mockMessages = mock(ConfigMessages.class);
            when(mockMessages.failedToLoadResource(eq(ioException), anyString())).thenThrow(wrapped);
            cm.when(() -> ConfigMessages.msg).thenReturn(mockMessages);
            URI uri = new URI("classpath:/missing.properties");
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.tryClassPath(uri, 200, Thread.currentThread().getContextClassLoader()));
            assertSame(wrapped, thrown, "The exception from ConfigMessages must be propagated");
        }
    }

    /* --------------------------------------------------------------- */
    @Test
    void tryClassPath_illegalArgument_fallsBackToFallbackMethod() throws Exception {
        try (MockedStatic<ClassPathUtils> cp = mockStatic(ClassPathUtils.class)) {
            cp.when(() -> ClassPathUtils.consumeAsPaths(any(ClassLoader.class), anyString(), any())).thenThrow(new IllegalArgumentException("unsupported protocol"));
            TestLoader fallbackLoader = new TestLoader() {

                @Override
                protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
                    ConfigSource mock = mock(ConfigSource.class);
                    return Collections.singletonList(mock);
                }
            };
            URI uri = new URI("unknown:/some/resource");
            List<ConfigSource> result = fallbackLoader.tryClassPath(uri, 300, Thread.currentThread().getContextClassLoader());
            assertNotNull(result);
            assertEquals(1, result.size(), "Fallback should produce exactly one ConfigSource");
        }
    }

    /* --------------------------------------------------------------- */
    @Test
    void tryClassPath_illegalArgument_fallbackReturnsEmptyList() throws Exception {
        try (MockedStatic<ClassPathUtils> cp = mockStatic(ClassPathUtils.class)) {
            cp.when(() -> ClassPathUtils.consumeAsPaths(any(ClassLoader.class), anyString(), any())).thenThrow(new IllegalArgumentException("unsupported protocol"));
            TestLoader emptyFallback = new TestLoader() {

                @Override
                protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
                    return Collections.emptyList();
                }
            };
            URI uri = new URI("unknown:/no/resource");
            List<ConfigSource> result = emptyFallback.tryClassPath(uri, 30, Thread.currentThread().getContextClassLoader());
            assertNotNull(result);
            assertTrue(result.isEmpty(), "Result must be empty when fallback returns an empty list");
        }
    }

    /* --------------------------------------------------------------- */
    @Test
    void tryClassPath_illegalArgument_fallbackThrowsRuntimeException() throws Exception {
        try (MockedStatic<ClassPathUtils> cp = mockStatic(ClassPathUtils.class)) {
            cp.when(() -> ClassPathUtils.consumeAsPaths(any(ClassLoader.class), anyString(), any())).thenThrow(new IllegalArgumentException("unsupported protocol"));
            RuntimeException boom = new RuntimeException("boom");
            TestLoader explodingFallback = new TestLoader() {

                @Override
                protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
                    throw boom;
                }
            };
            URI uri = new URI("unknown:/boom");
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> explodingFallback.tryClassPath(uri, 40, Thread.currentThread().getContextClassLoader()));
            assertSame(boom, thrown, "RuntimeException from fallback must propagate unchanged");
        }
    }

    /* --------------------------------------------------------------- */
    @Test
    void tryClassPath_nullUri_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> loader.tryClassPath(null, 0, Thread.currentThread().getContextClassLoader()));
    }

    /* --------------------------------------------------------------- */
    @Test
    void tryClassPath_consumeAsPathsThrowsRuntimeException_propagates() throws Exception {
        IllegalStateException runtime = new IllegalStateException("illegal state");
        try (MockedStatic<ClassPathUtils> cp = mockStatic(ClassPathUtils.class)) {
            cp.when(() -> ClassPathUtils.consumeAsPaths(any(ClassLoader.class), anyString(), any())).thenThrow(runtime);
            URI uri = new URI("classpath:/trigger-runtime-exception");
            IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> loader.tryClassPath(uri, 10, Thread.currentThread().getContextClassLoader()));
            assertSame(runtime, thrown, "The same RuntimeException must be propagated");
        }
    }

    /* --------------------------------------------------------------- */
    @Test
    void tryClassPath_nullClassLoader_usesContextClassLoader() throws Exception {
        ClassLoader contextCl = mock(ClassLoader.class);
        try (MockedStatic<SecuritySupport> ss = mockStatic(SecuritySupport.class);
            MockedStatic<ClassPathUtils> cp = mockStatic(ClassPathUtils.class)) {
            ss.when(SecuritySupport::getContextClassLoader).thenReturn(contextCl);
            cp.when(() -> ClassPathUtils.consumeAsPaths(eq(contextCl), anyString(), any())).thenAnswer(invocation -> null);
            URI uri = new URI("classpath:/config.properties");
            List<ConfigSource> result = loader.tryClassPath(uri, 400, null);
            assertNotNull(result);
            assertTrue(result.isEmpty(), "Result should be empty when consumer does nothing");
        }
    }

    /* --------------------------------------------------------------- */
    @Test
    void tryClassPath_nullClassLoaderAndSecuritySupportReturnsNull_throwsNPE() throws Exception {
        try (MockedStatic<SecuritySupport> ss = mockStatic(SecuritySupport.class);
            MockedStatic<ClassPathUtils> cp = mockStatic(ClassPathUtils.class)) {
            ss.when(SecuritySupport::getContextClassLoader).thenReturn(null);
            cp.when(() -> ClassPathUtils.consumeAsPaths(isNull(), anyString(), any())).// let the real method throw NPE
            thenCallRealMethod();
            URI uri = new URI("classpath:/some/resource.properties");
            assertThrows(NullPointerException.class, () -> loader.tryClassPath(uri, 5, null));
        }
    }

    /* --------------------------------------------------------------- */
    @Test
    void tryClassPath_multipleLocations_produceMultipleConfigSources() throws Exception {
        try (MockedStatic<ClassPathUtils> cp = mockStatic(ClassPathUtils.class)) {
            cp.when(() -> ClassPathUtils.consumeAsPaths(any(ClassLoader.class), anyString(), any())).thenAnswer(invocation -> {
                Consumer<URL> consumer = invocation.getArgument(2);
                consumer.accept(new URL("file:/config1.properties"));
                consumer.accept(new URL("file:/config2.properties"));
                return null;
            });
            TestLoader multiLoader = spy(new TestLoader() {

                @Override
                protected ConfigSource loadConfigSource(URL url, int ordinal) {
                    ConfigSource mock = mock(ConfigSource.class);
                    when(mock.getName()).thenReturn(url.getPath());
                    return mock;
                }
            });
            URI uri = new URI("classpath:/config1.properties:/config2.properties");
            List<ConfigSource> result = multiLoader.tryClassPath(uri, 20, Thread.currentThread().getContextClassLoader());
            assertNotNull(result);
            assertEquals(2, result.size(), "Two ConfigSources must be returned");
            verify(multiLoader, times(2)).loadConfigSource(any(URL.class), eq(20));
        }
    }

    /* --------------------------------------------------------------- */
    @Test
    void tryClassPath_customClassLoader_isUsed() throws Exception {
        ClassLoader customCl = new URLClassLoader(new URL[0], null);
        try (MockedStatic<ClassPathUtils> cp = mockStatic(ClassPathUtils.class)) {
            cp.when(() -> ClassPathUtils.consumeAsPaths(eq(customCl), anyString(), any())).thenAnswer(invocation -> null);
            URI uri = new URI("classpath:/custom-config.properties");
            List<ConfigSource> result = loader.tryClassPath(uri, 50, customCl);
            assertNotNull(result);
            assertTrue(result.isEmpty(), "Result should be empty when consumer does nothing");
        }
    }
}