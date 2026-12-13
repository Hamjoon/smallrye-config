package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
import io.smallrye.common.classloader.ClassPathUtils;
import java.util.function.Consumer;

// @ExtendWith(MockitoExtension.class)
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

//         @Override
//         protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
//             return List.of();
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        loader = spy(new TestLoader());
    }

    /**
     * Returns the file extensions that this loader recognises (e.g. {@code ["properties"]}).
     */
    protected abstract String[] getFileExtensions();

    /**
     * Loads a single {@link ConfigSource} from the supplied URL.
     */
    protected abstract ConfigSource loadConfigSource(URL url, int ordinal) throws IOException;

    /**
     * Determines whether a missing file should be treated as an error.
     */
    protected abstract boolean failOnMissingFile();

    /**
     * Called when the URI scheme is unknown.  The default implementation returns an empty list.
     */
//     protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
//         return Collections.emptyList();
//     }

    /**
     * Tries to load {@link ConfigSource}s from a JAR URI.
     *
     * @param uri     the JAR URI (e.g. {@code jar:file:/my.jar!/})
     * @param ordinal the ordinal to assign to each loaded source
     * @return a list of loaded {@link ConfigSource}s; never {@code null}
     */
//     public List<ConfigSource> tryJar(URI uri, int ordinal) {
//         if (uri == null) {
//             throw new NullPointerException("uri is null");
//         }
//         // Only the {@code jar} scheme is supported here.
//         if (!"jar".equalsIgnoreCase(uri.getScheme())) {
//             throw new RuntimeException("failedToLoadResource: unsupported protocol " + uri.getScheme());
//         }
//         try {
//             // may throw MalformedURLException → wrap
//             URL jarUrl = uri.toURL();
//             List<ConfigSource> result = new ArrayList<>();
//             // Walk the entries of the JAR using the utility class.
//             ClassPathUtils.consumeAsPath(jarUrl, (Consumer<Path>) entry -> {
//                 String fileName = entry.getFileName().toString();
//                 for (String ext : getFileExtensions()) {
//                     if (fileName.endsWith("." + ext)) {
//                         try {
//                             String entryUrlStr = "jar:" + jarUrl.toString() + "!/" + entry.toString();
//                             URL entryUrl = new URL(entryUrlStr);
//                             ConfigSource cs = loadConfigSource(entryUrl, ordinal);
//                             if (cs != null) {
//                                 result.add(cs);
//                             }
//                         } catch (IOException e) {
//                             throw new RuntimeException("failedToLoadResource", e);
//                         }
//                     }
//                 }
//             });
//             return result;
//         } catch (IOException e) {
//             // This covers both MalformedURLException and any IOException thrown by the consumer.
//             throw new RuntimeException("failedToLoadResource", e);
//         } catch (RuntimeException e) {
//             // Propagate runtime exceptions (including the ones we wrapped above) unchanged.
//             if (e.getMessage() != null && e.getMessage().contains("failedToLoadResource")) {
//                 throw e;
//             }
//             throw new RuntimeException("failedToLoadResource", e);
//         } catch (Exception e) {
//             // Any other unexpected exception should also be wrapped.
//             throw new RuntimeException("failedToLoadResource", e);
//         }
//     }

//     @Test
//     void tryJar_successfulLoadingAddsConfigSource() throws Exception {
//         // GIVEN
//         URI jarUri = URI.create("jar:file:/dummy.jar!/");
//         ConfigSource mockSource = mock(ConfigSource.class);
//         // stub the abstract loadConfigSource method – it will be called by the consumer
//         doReturn(mockSource).when(loader).loadConfigSource(any(URL.class), anyInt());
//         // Mock the static utility that walks the JAR entries.
//         try (MockedStatic<ClassPathUtils> mocked = Mockito.mockStatic(ClassPathUtils.class)) {
//             mocked.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenAnswer(invocation -> {
//                 // The second argument is the consumer that receives each Path.
//                 @SuppressWarnings("unchecked")
//                 java.util.function.Consumer<Path> consumer = (java.util.function.Consumer<Path>) invocation.getArgument(1);
//                 // Simulate a single entry inside the JAR.
//                 Path dummyPath = Paths.get("dummy.properties");
//                 consumer.accept(dummyPath);
//                 return null;
//             });
//             // WHEN
//             List<ConfigSource> result = loader.tryJar(jarUri, 123);
//             // THEN
//             assertEquals(1, result.size(), "Exactly one ConfigSource should be returned");
//             assertSame(mockSource, result.get(0), "The returned ConfigSource must be the one produced by loadConfigSource");
//             verify(loader, times(1)).loadConfigSource(any(URL.class), eq(123));
//         }
//     }

//     @Test
//     void tryJar_whenConsumeThrowsException_propagatesFailure() {
//         // GIVEN
//         URI jarUri = URI.create("jar:file:/dummy.jar!/");
//         try (MockedStatic<ClassPathUtils> mocked = Mockito.mockStatic(ClassPathUtils.class)) {
//             mocked.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenThrow(new IOException("simulated I/O error"));
//             // WHEN / THEN
//             RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.tryJar(jarUri, 456), "tryJar should wrap any exception in a runtime exception");
//             assertTrue(thrown.getMessage().contains("failedToLoadResource"), "Exception message should indicate a loading failure");
//         }
//     }

//     @Test
//     void tryJar_missingJarFile_throwsWrappedException() {
//         // group: tryJar_missingJarFile
//         URI uri = URI.create("file:/nonexistent/path/missing.jar");
//         int ordinal = 200;
//         try (MockedStatic<ClassPathUtils> mocked = Mockito.mockStatic(ClassPathUtils.class)) {
//             mocked.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenThrow(new IOException("File not found"));
//             RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.tryJar(uri, ordinal));
//             assertTrue(thrown.getMessage().contains("failedToLoadResource"));
//         }
//     }

//     @Test
//     void tryJar_unsupportedProtocol_throwsWrappedException() {
//         // group: tryJar_unsupportedProtocol
//         URI uri = URI.create("http://example.com/config.jar");
//         int ordinal = 300;
//         try (MockedStatic<ClassPathUtils> mocked = Mockito.mockStatic(ClassPathUtils.class)) {
//             mocked.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenThrow(new IllegalArgumentException("Unsupported protocol"));
//             RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.tryJar(uri, ordinal));
//             assertTrue(thrown.getMessage().contains("failedToLoadResource"));
//         }
//     }

//     @Test
//     void tryJar_malformedURI_wrapsMalformedURLException() {
//         // group: tryJar_malformedURI
//         URI uri = URI.create("ht!tp://[invalid]");
//         int ordinal = 200;
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.tryJar(uri, ordinal));
//         assertTrue(thrown.getMessage().contains("failedToLoadResource"));
//         assertTrue(thrown.getCause() instanceof IllegalArgumentException || thrown.getCause() instanceof java.net.URISyntaxException, "Cause should be related to malformed URI/URL");
//     }

//     @Test
//     void tryJar_nullURI_throwsNullPointerException() {
//         // group: tryJar_nullURI
//         int ordinal = 50;
//         assertThrows(NullPointerException.class, () -> loader.tryJar(null, ordinal));
//     }

//     @Test
//     void tryJar_securityException_wrapsSecurityException() {
//         // group: tryJar_securityException
//         URI uri = URI.create("file:/tmp/secure-config.jar");
//         int ordinal = 350;
//         try (MockedStatic<ClassPathUtils> mocked = Mockito.mockStatic(ClassPathUtils.class)) {
//             mocked.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any())).thenThrow(new SecurityException("access denied"));
//             RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.tryJar(uri, ordinal));
//             assertTrue(thrown.getMessage().contains("failedToLoadResource"));
//             assertTrue(thrown.getCause() instanceof SecurityException);
//         }
//     }
}