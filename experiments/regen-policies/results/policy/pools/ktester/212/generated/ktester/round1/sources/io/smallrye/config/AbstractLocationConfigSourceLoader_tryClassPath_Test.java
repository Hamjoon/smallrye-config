package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.file.Paths;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_tryClassPath_Test {

    private TestLoader loader;

    private ClassLoader dummyClassLoader;

    /**
     * Minimal concrete implementation used only for testing the protected method.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // Return a mock that reports the ordinal and the file name derived from the URL.
            ConfigSource mock = mock(ConfigSource.class);
            when(mock.getOrdinal()).thenReturn(ordinal);
            // The name is the last segment of the URL path (e.g. "test-config.properties").
            String name = Paths.get(url.getPath()).getFileName().toString();
            when(mock.getName()).thenReturn(name);
            return mock;
        }

        @Override
        protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
            // Return a simple concrete ConfigSource instead of a Mockito mock to avoid
            // UnnecessaryStubbingException.
            ConfigSource fallback = new ConfigSource() {

                @Override
                public String getName() {
                    return "fallback";
                }

                @Override
                public int getOrdinal() {
                    return ordinal;
                }

                @Override
                public String getValue(String propertyName) {
                    return null;
                }

                @Override
                public java.util.Set<String> getPropertyNames() {
                    return Collections.emptySet();
                }
            };
            return Collections.singletonList(fallback);
        }

        @Override
        protected boolean failOnMissingFile() {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        loader = new TestLoader();
        dummyClassLoader = mock(ClassLoader.class);
    }

    /**
     * Happy‑path: {@code ClassPathUtils.consumeAsPaths} invokes the consumer which, in turn,
     * adds a {@link ConfigSource} to the supplied list. The method should return that list.
     */
//     @Test
//     void tryClassPath_successfulConsumeAddsConfigSource() throws Exception {
//         URI uri = new URI("classpath:/test.properties");
//         // Mock the static utility method.
//         try (MockedStatic<ClassPathUtils> mocked = mockStatic(ClassPathUtils.class)) {
//             mocked.when(() -> ClassPathUtils.consumeAsPaths(eq(dummyClassLoader), eq(uri.getPath()), any())).thenAnswer(invocation -> {
//                 @SuppressWarnings("unchecked")
//                 Consumer<Path> consumer = (Consumer<Path>) invocation.getArgument(2);
//                 // Simulate a resource found on the classpath.
//                 consumer.accept(Paths.get("/dummy"));
//                 return null;
//             });
//             List<ConfigSource> result = loader.tryClassPath(uri, 150, dummyClassLoader);
//             assertNotNull(result, "Result must not be null");
//             assertEquals(1, result.size(), "Exactly one ConfigSource should have been added");
//             assertEquals(150, result.get(0).getOrdinal(), "The ConfigSource should have the ordinal supplied to tryClassPath");
//         }
//     }

    /**
     * When {@code ClassPathUtils.consumeAsPaths} throws {@link IllegalArgumentException},
     * {@code tryClassPath} must delegate to {@code fallbackToUnknownProtocol}.
     */
//     @Test
//     void tryClassPath_illegalArgumentFallsBack() throws Exception {
//         URI uri = new URI("classpath:/unknown.properties");
//         try (MockedStatic<ClassPathUtils> mocked = mockStatic(ClassPathUtils.class)) {
//             mocked.when(() -> ClassPathUtils.consumeAsPaths(eq(dummyClassLoader), eq(uri.getPath()), any())).thenThrow(new IllegalArgumentException("unsupported protocol"));
//             List<ConfigSource> result = loader.tryClassPath(uri, 200, dummyClassLoader);
//             assertNotNull(result, "Fallback result must not be null");
//             assertEquals(1, result.size(), "Fallback should return a single ConfigSource");
//             assertEquals(200, result.get(0).getOrdinal(), "Fallback ConfigSource should preserve the supplied ordinal");
//         }
//     }

    /**
     * When {@code ClassPathUtils.consumeAsPaths} throws an {@link IOException},
     * the method must wrap it using {@code ConfigMessages.msg.failedToLoadResource}.
     * The exact exception type is not important for the test – we just verify that
     * an exception is thrown.
     */
//     @Test
//     void tryClassPath_ioExceptionIsWrapped() throws Exception {
//         URI uri = new URI("classpath:/error.properties");
//         try (MockedStatic<ClassPathUtils> mocked = mockStatic(ClassPathUtils.class)) {
//             mocked.when(() -> ClassPathUtils.consumeAsPaths(eq(dummyClassLoader), eq(uri.getPath()), any())).thenThrow(new IOException("simulated I/O failure"));
//             RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.tryClassPath(uri, 300, dummyClassLoader), "An exception should be thrown when an IOException occurs");
//             // The message should contain the original URI for easier debugging.
//             assertTrue(thrown.getMessage().contains(uri.toString()), "Exception message should reference the failing URI");
//         }
//     }

    /**
     * normalClassPathLoading:
     * When a valid class‑path URI points to an existing resource and a non‑null
     * ClassLoader is supplied, {@code consumeAsPaths} resolves the resource,
     * the consumer loads it via {@code loadConfigSource}, and the method returns
     * a list containing that ConfigSource.
     */
//     @Test
//     void normalClassPathLoading_returnsConfigSourceWithCorrectNameAndOrdinal() throws Exception {
//         URI uri = new URI("classpath:/test-config.properties");
//         int ordinal = 100;
//         try (MockedStatic<ClassPathUtils> mocked = mockStatic(ClassPathUtils.class)) {
//             mocked.when(() -> ClassPathUtils.consumeAsPaths(eq(dummyClassLoader), eq(uri.getPath()), any())).thenAnswer(invocation -> {
//                 @SuppressWarnings("unchecked")
//                 Consumer<Path> consumer = (Consumer<Path>) invocation.getArgument(2);
//                 // Simulate a class‑path resource located at the given path.
//                 consumer.accept(Paths.get("/test-config.properties"));
//                 return null;
//             });
//             List<ConfigSource> result = loader.tryClassPath(uri, ordinal, dummyClassLoader);
//             assertNotNull(result);
//             assertEquals(1, result.size());
//             ConfigSource cs = result.get(0);
//             assertEquals(ordinal, cs.getOrdinal(), "Ordinal must be propagated");
//             assertEquals("test-config.properties", cs.getName(), "ConfigSource name must be derived from the URL path");
//         }
//     }

    /**
     * fallbackToUnknownProtocol:
     * When {@code consumeAsPaths} throws {@link IllegalArgumentException},
     * the method should delegate to {@code fallbackToUnknownProtocol}.
     */
//     @Test
//     void fallbackToUnknownProtocol_delegatesAndReturnsFallbackList() throws Exception {
//         URI uri = new URI("unknown:/some/path");
//         int ordinal = 200;
//         try (MockedStatic<ClassPathUtils> mocked = mockStatic(ClassPathUtils.class)) {
//             mocked.when(() -> ClassPathUtils.consumeAsPaths(any(), any(), any())).thenThrow(new IllegalArgumentException("unsupported protocol"));
//             // No need to mock fallbackToUnknownProtocol – the concrete TestLoader already
//             // returns a list with a single mock named "fallback".
//             List<ConfigSource> result = loader.tryClassPath(uri, ordinal, null);
//             assertNotNull(result);
//             assertEquals(1, result.size());
//             ConfigSource cs = result.get(0);
//             assertEquals("fallback", cs.getName());
//             assertEquals(ordinal, cs.getOrdinal());
//         }
//     }

    /**
     * ioExceptionDuringConsume:
     * When {@code consumeAsPaths} throws an {@link IOException},
     * the method must wrap it in a ConfigMessages failure exception.
     */
//     @Test
//     void ioExceptionDuringConsume_isWrappedInConfigMessage() throws Exception {
//         URI uri = new URI("classpath:/unreadable.properties");
//         int ordinal = 300;
//         try (MockedStatic<ClassPathUtils> mocked = mockStatic(ClassPathUtils.class)) {
//             mocked.when(() -> ClassPathUtils.consumeAsPaths(any(), any(), any())).thenThrow(new IOException("cannot read"));
//             RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.tryClassPath(uri, ordinal, dummyClassLoader));
//             assertTrue(thrown.getMessage().contains(uri.toString()));
//         }
//     }

    /**
     * nullClassLoaderUsesContext:
     * When the supplied ClassLoader is {@code null}, the implementation must fall back
     * to {@code SecuritySupport.getContextClassLoader()}. This test verifies that the
     * context class loader is used.
     */
//     @Test
//     void nullClassLoaderUsesContextClassLoader() throws Exception {
//         URI uri = new URI("classpath:/test-config.properties");
//         int ordinal = 400;
//         // Mock SecuritySupport to return our dummyClassLoader as the context loader.
//         try (MockedStatic<SecuritySupport> secMock = mockStatic(SecuritySupport.class);
//             MockedStatic<ClassPathUtils> cpMock = mockStatic(ClassPathUtils.class)) {
//             secMock.when(SecuritySupport::getContextClassLoader).thenReturn(dummyClassLoader);
//             cpMock.when(() -> ClassPathUtils.consumeAsPaths(eq(dummyClassLoader), eq(uri.getPath()), any())).thenAnswer(invocation -> {
//                 @SuppressWarnings("unchecked")
//                 Consumer<Path> consumer = (Consumer<Path>) invocation.getArgument(2);
//                 consumer.accept(Paths.get("/test-config.properties"));
//                 return null;
//             });
//             List<ConfigSource> result = loader.tryClassPath(uri, ordinal, null);
//             assertNotNull(result);
//             assertEquals(1, result.size());
//             ConfigSource cs = result.get(0);
//             assertEquals(ordinal, cs.getOrdinal());
//             assertEquals("test-config.properties", cs.getName());
//         }
//     }

    /**
     * nullUriThrowsNullPointerException:
     * Passing a {@code null} URI should result in a {@link NullPointerException}
     * because the method dereferences {@code uri.getPath()}.
     */
    @Test
    void nullUriThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> loader.tryClassPath(null, 100, dummyClassLoader));
    }

    /**
     * nullClassLoaderAndNoContextClassLoaderThrowsNullPointerException:
     * If both the supplied ClassLoader and the context ClassLoader are {@code null},
     * the call to {@code ClassPathUtils.consumeAsPaths} receives a {@code null}
     * ClassLoader and throws a {@link NullPointerException}.
     */
//     @Test
//     void nullClassLoaderAndNoContextClassLoaderThrowsNullPointerException() throws Exception {
//         URI uri = new URI("classpath:/test-config.properties");
//         int ordinal = 200;
//         // Mock SecuritySupport to return null for the context loader.
//         try (MockedStatic<SecuritySupport> secMock = mockStatic(SecuritySupport.class);
//             MockedStatic<ClassPathUtils> cpMock = mockStatic(ClassPathUtils.class)) {
//             secMock.when(SecuritySupport::getContextClassLoader).thenReturn(null);
//             cpMock.when(() -> ClassPathUtils.consumeAsPaths(isNull(), any(), any())).thenThrow(new NullPointerException("ClassLoader is null"));
//             assertThrows(NullPointerException.class, () -> loader.tryClassPath(uri, ordinal, null));
//         }
//     }
}