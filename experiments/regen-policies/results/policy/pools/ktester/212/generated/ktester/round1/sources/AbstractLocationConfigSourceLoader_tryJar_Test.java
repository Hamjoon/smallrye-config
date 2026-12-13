package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import io.smallrye.common.classloader.ClassPathUtils;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_tryJar_Test {

    private TestLoader loader;

    /**
     * Simple concrete implementation used only for testing.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            return new String[] { "properties" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // In the tests we will spy on this method, so the body is not important.
            return null;
        }

        @Override
        protected boolean failOnMissingFile() {
            return false;
        }

        @Override
        protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
            return List.of();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        loader = spy(new TestLoader());
    }

    @Test
    void tryJar_successfulLoadingAddsConfigSource() throws Exception {
        // GIVEN
        URI jarUri = URI.create("jar:file:/dummy.jar!/");
        ConfigSource mockSource = mock(ConfigSource.class);
        // stub the abstract loadConfigSource method – it will be called by the consumer
        doReturn(mockSource).when(loader).loadConfigSource(any(URL.class), anyInt());
        // Mock the static utility that walks the JAR entries.
        try (MockedStatic<ClassPathUtils> mocked = Mockito.mockStatic(ClassPathUtils.class)) {
            mocked.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenAnswer(invocation -> {
                // The second argument is the consumer that receives each Path.
                @SuppressWarnings("unchecked")
                java.util.function.Consumer<Path> consumer = (java.util.function.Consumer<Path>) invocation.getArgument(1);
                // Simulate a single entry inside the JAR.
                Path dummyPath = Paths.get("dummy.properties");
                consumer.accept(dummyPath);
                return null;
            });
            // WHEN
            List<ConfigSource> result = loader.tryJar(jarUri, 123);
            // THEN
            assertEquals(1, result.size(), "Exactly one ConfigSource should be returned");
            assertSame(mockSource, result.get(0), "The returned ConfigSource must be the one produced by loadConfigSource");
            verify(loader, times(1)).loadConfigSource(any(URL.class), eq(123));
        }
    }

    @Test
    void tryJar_whenConsumeThrowsException_propagatesFailure() {
        // GIVEN
        URI jarUri = URI.create("jar:file:/dummy.jar!/");
        try (MockedStatic<ClassPathUtils> mocked = Mockito.mockStatic(ClassPathUtils.class)) {
            mocked.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenThrow(new IOException("simulated I/O error"));
            // WHEN / THEN
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.tryJar(jarUri, 456), "tryJar should wrap any exception in a runtime exception");
            assertTrue(thrown.getMessage().contains("failedToLoadResource"), "Exception message should indicate a loading failure");
        }
    }

//     @Test
//     void tryJar_successfulLoad_validJar_returnsOneSourceWithCorrectOrdinal() {
//         // group: tryJar_successfulLoad
//         URI uri = URI.create("file:/tmp/test-config.jar");
//         int ordinal = 100;
//         ConfigSource mockSource = mock(ConfigSource.class);
//         doReturn(mockSource).when(loader).loadConfigSource(any(URL.class), eq(ordinal));
//         try (MockedStatic<ClassPathUtils> mocked = Mockito.mockStatic(ClassPathUtils.class)) {
//             mocked.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenAnswer(invocation -> {
//                 @SuppressWarnings("unchecked")
//                 java.util.function.Consumer<Path> consumer = (java.util.function.Consumer<Path>) invocation.getArgument(1);
//                 consumer.accept(Paths.get("application.properties"));
//                 return null;
//             });
//             List<ConfigSource> result = loader.tryJar(uri, ordinal);
//             assertEquals(1, result.size(), "List size should be 1");
//             assertSame(mockSource, result.get(0), "ConfigSource should be the one returned by loadConfigSource");
//             verify(loader).loadConfigSource(any(URL.class), eq(ordinal));
//         }
//     }

    @Test
    void tryJar_missingJarFile_throwsWrappedException() {
        // group: tryJar_missingJarFile
        URI uri = URI.create("file:/nonexistent/path/missing.jar");
        int ordinal = 200;
        try (MockedStatic<ClassPathUtils> mocked = Mockito.mockStatic(ClassPathUtils.class)) {
            mocked.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenThrow(new IOException("File not found"));
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.tryJar(uri, ordinal));
            assertTrue(thrown.getMessage().contains("failedToLoadResource"));
        }
    }

    @Test
    void tryJar_unsupportedProtocol_throwsWrappedException() {
        // group: tryJar_unsupportedProtocol
        URI uri = URI.create("http://example.com/config.jar");
        int ordinal = 300;
        try (MockedStatic<ClassPathUtils> mocked = Mockito.mockStatic(ClassPathUtils.class)) {
            mocked.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenThrow(new IllegalArgumentException("Unsupported protocol"));
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.tryJar(uri, ordinal));
            assertTrue(thrown.getMessage().contains("failedToLoadResource"));
        }
    }

//     @Test
//     void tryJar_multipleConfigSources_threeMatchingEntries() {
//         // group: tryJar_multipleConfigSources
//         URI uri = URI.create("file:/tmp/multi-config.jar");
//         int ordinal = 150;
//         ConfigSource cs1 = mock(ConfigSource.class);
//         ConfigSource cs2 = mock(ConfigSource.class);
//         ConfigSource cs3 = mock(ConfigSource.class);
//         // Return different mock sources for each call
//         doReturn(cs1, cs2, cs3).when(loader).loadConfigSource(any(URL.class), eq(ordinal));
//         try (MockedStatic<ClassPathUtils> mocked = Mockito.mockStatic(ClassPathUtils.class)) {
//             mocked.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenAnswer(invocation -> {
//                 @SuppressWarnings("unchecked")
//                 java.util.function.Consumer<Path> consumer = (java.util.function.Consumer<Path>) invocation.getArgument(1);
//                 consumer.accept(Paths.get("a.properties"));
//                 consumer.accept(Paths.get("b.properties"));
//                 consumer.accept(Paths.get("c.properties"));
//                 return null;
//             });
//             List<ConfigSource> result = loader.tryJar(uri, ordinal);
//             assertEquals(3, result.size(), "List size should be 3");
//             assertIterableEquals(List.of(cs1, cs2, cs3), result, "ConfigSources must be returned in the order they were added");
//         }
//     }

//     @Test
//     void tryJar_noMatchingExtensions_returnsEmptyList() {
//         // group: tryJar_noMatchingExtensions
//         URI uri = URI.create("file:/tmp/empty-config.jar");
//         int ordinal = 75;
//         try (MockedStatic<ClassPathUtils> mocked = Mockito.mockStatic(ClassPathUtils.class)) {
//             mocked.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenAnswer(invocation -> {
//                 @SuppressWarnings("unchecked")
//                 java.util.function.Consumer<Path> consumer = (java.util.function.Consumer<Path>) invocation.getArgument(1);
//                 // Path with an unsupported extension
//                 consumer.accept(Paths.get("readme.txt"));
//                 return null;
//             });
//             List<ConfigSource> result = loader.tryJar(uri, ordinal);
//             assertTrue(result.isEmpty(), "Result list should be empty when no entries match extensions");
//             verify(loader, never()).loadConfigSource(any(URL.class), anyInt());
//         }
//     }

//     @Test
//     void tryJar_loadConfigSourceIOException_wrapsException() {
//         // group: tryJar_loadConfigSourceIOException
//         URI uri = URI.create("file:/tmp/bad-config.jar");
//         int ordinal = 120;
//         // Simulate IOException from loadConfigSource on first entry
//         try (MockedStatic<ClassPathUtils> mocked = Mockito.mockStatic(ClassPathUtils.class)) {
//             mocked.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenAnswer(invocation -> {
//                 @SuppressWarnings("unchecked")
//                 java.util.function.Consumer<Path> consumer = (java.util.function.Consumer<Path>) invocation.getArgument(1);
//                 // The consumer will invoke loadConfigSource which throws IOException
//                 consumer.accept(Paths.get("bad.properties"));
//                 return null;
//             });
//             doThrow(new IOException("cannot read")).when(loader).loadConfigSource(any(URL.class), eq(ordinal));
//             RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.tryJar(uri, ordinal));
//             assertTrue(thrown.getMessage().contains("failedToLoadResource"));
//             assertTrue(thrown.getCause() instanceof IOException);
//         }
//     }

    @Test
    void tryJar_malformedURI_wrapsMalformedURLException() {
        // group: tryJar_malformedURI
        URI uri = URI.create("ht!tp://[invalid]");
        int ordinal = 200;
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.tryJar(uri, ordinal));
        assertTrue(thrown.getMessage().contains("failedToLoadResource"));
        assertTrue(thrown.getCause() instanceof IllegalArgumentException || thrown.getCause() instanceof java.net.URISyntaxException, "Cause should be related to malformed URI/URL");
    }

    @Test
    void tryJar_nullURI_throwsNullPointerException() {
        // group: tryJar_nullURI
        int ordinal = 50;
        assertThrows(NullPointerException.class, () -> loader.tryJar(null, ordinal));
    }

//     @Test
//     void tryJar_negativeOrdinal_allowsNegativeValue() {
//         // group: tryJar_negativeOrdinal
//         URI uri = URI.create("file:/tmp/neg-ordinal.jar");
//         int ordinal = -10;
//         ConfigSource mockSource = mock(ConfigSource.class);
//         doReturn(mockSource).when(loader).loadConfigSource(any(URL.class), eq(ordinal));
//         try (MockedStatic<ClassPathUtils> mocked = Mockito.mockStatic(ClassPathUtils.class)) {
//             mocked.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenAnswer(invocation -> {
//                 @SuppressWarnings("unchecked")
//                 java.util.function.Consumer<Path> consumer = (java.util.function.Consumer<Path>) invocation.getArgument(1);
//                 consumer.accept(Paths.get("neg.properties"));
//                 return null;
//             });
//             List<ConfigSource> result = loader.tryJar(uri, ordinal);
//             assertEquals(1, result.size());
//             verify(loader).loadConfigSource(any(URL.class), eq(ordinal));
//         }
//     }

//     @Test
//     void tryJar_loadConfigSourceRuntimeException_wrapsOriginal() {
//         // group: tryJar_loadConfigSourceRuntimeException
//         URI uri = URI.create("file:/tmp/runtime-exception.jar");
//         int ordinal = 250;
//         NullPointerException npe = new NullPointerException("boom");
//         doThrow(npe).when(loader).loadConfigSource(any(URL.class), eq(ordinal));
//         try (MockedStatic<ClassPathUtils> mocked = Mockito.mockStatic(ClassPathUtils.class)) {
//             mocked.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenAnswer(invocation -> {
//                 @SuppressWarnings("unchecked")
//                 java.util.function.Consumer<Path> consumer = (java.util.function.Consumer<Path>) invocation.getArgument(1);
//                 consumer.accept(Paths.get("runtime.properties"));
//                 return null;
//             });
//             RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.tryJar(uri, ordinal));
//             assertTrue(thrown.getMessage().contains("failedToLoadResource"));
//             assertSame(npe, thrown.getCause(), "Original NullPointerException should be the cause");
//         }
//     }

    @Test
    void tryJar_securityException_wrapsSecurityException() {
        // group: tryJar_securityException
        URI uri = URI.create("file:/tmp/secure-config.jar");
        int ordinal = 350;
        try (MockedStatic<ClassPathUtils> mocked = Mockito.mockStatic(ClassPathUtils.class)) {
            mocked.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenThrow(new SecurityException("access denied"));
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.tryJar(uri, ordinal));
            assertTrue(thrown.getMessage().contains("failedToLoadResource"));
            assertTrue(thrown.getCause() instanceof SecurityException);
        }
    }
}