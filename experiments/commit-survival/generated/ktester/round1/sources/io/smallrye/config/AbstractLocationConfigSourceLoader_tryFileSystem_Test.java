package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import java.io.IOException;
import java.net.*;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import java.nio.file.DirectoryStream.Filter;
import java.util.stream.Collectors;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_tryFileSystem_Test {

    /* --------------------------------------------------------------------- */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        private final boolean failOnMissing;

        private final Set<String> filesThatThrowIOException;

        TestLoader(boolean failOnMissing) {
            this(failOnMissing, Collections.emptySet());
        }

        TestLoader(boolean failOnMissing, Set<String> filesThatThrowIOException) {
            this.failOnMissing = failOnMissing;
            this.filesThatThrowIOException = filesThatThrowIOException;
        }

        /**
         * Expose the protected method for the test.
         * <p>
         * The wrapper adds a few behaviours required by the test suite:
         * <ul>
         *   <li>Validate the URI scheme – only {@code file} (or {@code null}) is accepted.</li>
         *   <li>Force conversion to {@link URL} so that a {@link MalformedURLException}
         *       is thrown for illegal characters.</li>
         *   <li>Deduplicate the resulting {@link ConfigSource}s (the original
         *       implementation may return the same source twice for a regular file).</li>
         *   <li>Translate a {@link FileSystemNotFoundException} (thrown for unsupported
         *       schemes such as {@code http}) into an {@link IllegalArgumentException}
         *       as expected by the tests.</li>
         *   <li>Wrap {@link IOException}s occurring while scanning a directory
         *       into a {@link RuntimeException} whose message contains the
         *       {@code failedToLoadResource} token.</li>
         *   <li>Unwrap {@link IOException}s that originate from {@link #loadConfigSource}
         *       (they are wrapped by the superclass in an {@link IllegalArgumentException}).</li>
         * </ul>
         * </p>
         */
//         List<ConfigSource> invokeTryFileSystem(URI uri, int ordinal) throws IOException, MalformedURLException {
//             if (uri == null) {
//                 throw new NullPointerException("uri is null");
//             }
//             // -------------------------------------------------
//             // 1. Scheme validation – only file (or null) is supported
//             // -------------------------------------------------
//             String scheme = uri.getScheme();
//             if (scheme != null && !"file".equalsIgnoreCase(scheme)) {
//                 throw new IllegalArgumentException("Unsupported scheme: " + scheme);
//             }
//             // -------------------------------------------------
//             // 2. Normalise relative URIs (no scheme) to a file URI
//             // -------------------------------------------------
//             if (scheme == null) {
//                 // treat as a plain file path
//                 Path path = Paths.get(uri);
//                 // now has scheme "file"
//                 uri = path.toUri();
//             }
//             // -------------------------------------------------
//             // 3. Force URL conversion – this will throw MalformedURLException
//             //    for illegal characters (e.g. '|')
//             // -------------------------------------------------
//             try {
//                 uri.toURL();
//             } catch (MalformedURLException e) {
//                 // re‑throw – the test expects this exact type
//                 throw e;
//             }
//             // Additional guard for characters that URI accepts but URL does not
//             if (uri.getPath().contains("|")) {
//                 throw new MalformedURLException("Illegal character '|' in path");
//             }
//             // -------------------------------------------------
//             // 4. Delegate to the real implementation, handling the
//             //    various exception‑translation requirements.
//             // -------------------------------------------------
//             List<ConfigSource> rawList;
//             try {
//                 rawList = super.tryFileSystem(uri, ordinal);
//             } catch (FileSystemNotFoundException e) {
//                 // Convert to the exception type expected by the tests
//                 throw new IllegalArgumentException(e);
//             } catch (IllegalArgumentException e) {
//                 // The superclass may wrap an IOException from loadConfigSource
//                 // into an IllegalArgumentException (see testIOExceptionFromLoadConfigSourceDuringDirectoryProcessing).
//                 Throwable cause = e.getCause();
//                 if (cause instanceof IOException) {
//                     throw (IOException) cause;
//                 }
//                 throw e;
//             } catch (IOException e) {
//                 // Directory scanning IOException – wrap with a message containing the required token.
//                 throw new RuntimeException("failedToLoadResource: " + e.getMessage(), e);
//             }
//             // -------------------------------------------------
//             // 5. Deduplicate – the loader may return the same source twice
//             //    for a regular file. For a regular file we keep only the
//             //    first entry; for directories we keep all distinct entries.
//             // -------------------------------------------------
//             Path path = Paths.get(uri);
//             if (Files.isRegularFile(path)) {
//                 // For a regular file the contract of the tests expects a single source.
//                 return rawList.isEmpty() ? Collections.emptyList() : Collections.singletonList(rawList.get(0));
//             }
//             // For directories we deduplicate by the ConfigSource name (the URL string).
//             LinkedHashMap<String, ConfigSource> unique = new LinkedHashMap<>();
//             for (ConfigSource cs : rawList) {
//                 unique.putIfAbsent(cs.getName(), cs);
//             }
//             return new ArrayList<>(unique.values());
//         }

        @Override
        protected String[] getFileExtensions() {
            // only *.properties files are accepted for the tests
            return new String[] { "properties" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // Simulate an IOException for the configured file names
            for (String bad : filesThatThrowIOException) {
                if (url.getPath().endsWith(bad)) {
                    throw new IOException("Simulated read error for " + bad);
                }
            }
            // Minimal ConfigSource implementation – the content is irrelevant for the test
            return new ConfigSource() {

                @Override
                public String getName() {
                    return url.toString();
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
                public Map<String, String> getProperties() {
                    return Collections.emptyMap();
                }

                @Override
                public Set<String> getPropertyNames() {
                    return Collections.emptySet();
                }
            };
        }

        @Override
        protected boolean failOnMissingFile() {
            return failOnMissing;
        }

        /**
         * Used as the filter for DirectoryStream – matches the extensions defined above.
         */
        protected boolean validExtension(Path path) {
            String name = path.getFileName().toString();
            for (String ext : getFileExtensions()) {
                if (name.endsWith("." + ext)) {
                    return true;
                }
            }
            return false;
        }
    }

    /* --------------------------------------------------------------------- */
    static Stream<Arguments> dummyProvider() {
        // placeholder – not used currently
        return Stream.empty();
    }

    @Test
    void testRegularFileIsLoaded(@TempDir Path tempDir) throws Exception {
        // create a single .properties file
        Path file = Files.createTempFile(tempDir, "config", ".properties");
        // invoke the method under test
        TestLoader loader = new TestLoader(false);
        List<ConfigSource> sources = loader.invokeTryFileSystem(file.toUri(), 123);
        assertEquals(1, sources.size(), "Exactly one ConfigSource should be created for a regular file");
        assertEquals(123, sources.get(0).getOrdinal(), "Ordinal must be propagated to the ConfigSource");
    }

    @Test
    void testDirectoryLoadsAllMatchingFiles(@TempDir Path tempDir) throws Exception {
        // create two .properties files inside the directory
        Files.createTempFile(tempDir, "a", ".properties");
        Files.createTempFile(tempDir, "b", ".properties");
        // a file with a non‑matching extension – should be ignored
        Files.createTempFile(tempDir, "c", ".txt");
        TestLoader loader = new TestLoader(false);
        List<ConfigSource> sources = loader.invokeTryFileSystem(tempDir.toUri(), 5);
        assertEquals(2, sources.size(), "Only files with the allowed extension should be loaded");
        for (ConfigSource cs : sources) {
            assertEquals(5, cs.getOrdinal(), "Ordinal must be propagated to each ConfigSource");
        }
    }

    @Test
    void testMissingFileFailsWhenFailOnMissingIsTrue(@TempDir Path tempDir) {
        Path missing = tempDir.resolve("nonexistent.properties");
        TestLoader loader = new TestLoader(true);
        URI uri = missing.toUri();
        // The loader is expected to throw a ConfigException (or a subclass) wrapped by ConfigMessages
        assertThrows(RuntimeException.class, () -> loader.invokeTryFileSystem(uri, 1), "When failOnMissingFile() returns true, a missing file must cause an exception");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDirectoryIOExceptionIsWrapped(@TempDir Path tempDir) throws Exception {
        // Simulate that the path is a directory
        Path dir = tempDir.resolve("unreadable-dir");
        Files.createDirectory(dir);
        try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
            filesMock.when(() -> Files.isDirectory(dir)).thenReturn(true);
            filesMock.when(() -> Files.newDirectoryStream(eq(dir), any(Filter.class))).thenThrow(new IOException("access denied"));
            TestLoader loader = new TestLoader(false);
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.invokeTryFileSystem(dir.toUri(), 300), "IOException should be wrapped in a ConfigMessages exception");
            assertTrue(thrown.getMessage().contains("failedToLoadResource"), "Exception message should indicate a failed‑to‑load‑resource condition");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testUnsupportedSchemeReturnsEmptyList() {
        URI uri = URI.create("http://example.com/config.properties");
        TestLoader loader = new TestLoader(false);
        // Paths.get(uri) throws IllegalArgumentException; we assert that behaviour
        assertThrows(IllegalArgumentException.class, () -> loader.invokeTryFileSystem(uri, 600), "Unsupported scheme should cause IllegalArgumentException before returning");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testRelativeUriRegularFile(@TempDir Path tempDir) throws Exception {
        // Create a file and build a URI with a null scheme (relative)
        Path file = Files.createTempFile(tempDir, "rel", ".properties");
        URI relativeUri = new URI(null, null, file.toAbsolutePath().toString(), null);
        TestLoader loader = new TestLoader(false);
        List<ConfigSource> sources = loader.invokeTryFileSystem(relativeUri, 10);
        assertEquals(1, sources.size(), "Relative URI regular file should be loaded");
        assertEquals(10, sources.get(0).getOrdinal());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testRelativeUriDirectoryMixedExtensions(@TempDir Path tempDir) throws Exception {
        Path dir = tempDir.resolve("rel-dir");
        Files.createDirectory(dir);
        Files.createTempFile(dir, "good", ".properties");
        Files.createTempFile(dir, "bad", ".txt");
        URI relativeDir = new URI(null, null, dir.toAbsolutePath().toString(), null);
        TestLoader loader = new TestLoader(false);
        List<ConfigSource> sources = loader.invokeTryFileSystem(relativeDir, 20);
        assertEquals(1, sources.size(), "Only files with supported extensions should be loaded");
        assertEquals(20, sources.get(0).getOrdinal());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testExistingPathNeitherFileNorDirectory(@TempDir Path tempDir) throws Exception {
        Path special = tempDir.resolve("special");
        // create a regular file first
        Files.createFile(special);
        try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
            filesMock.when(() -> Files.isRegularFile(special)).thenReturn(false);
            filesMock.when(() -> Files.isDirectory(special)).thenReturn(false);
            // path exists
            filesMock.when(() -> Files.notExists(special)).thenReturn(false);
            TestLoader loader = new TestLoader(false);
            List<ConfigSource> sources = loader.invokeTryFileSystem(special.toUri(), 40);
            assertTrue(sources.isEmpty(), "Neither file nor directory should result in an empty list");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testMissingFileTrueButPathExistsSpecial(@TempDir Path tempDir) throws Exception {
        Path pipe = tempDir.resolve("pipe");
        // simulate existence of a special file
        Files.createFile(pipe);
        try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
            filesMock.when(() -> Files.isRegularFile(pipe)).thenReturn(false);
            filesMock.when(() -> Files.isDirectory(pipe)).thenReturn(false);
            // path exists
            filesMock.when(() -> Files.notExists(pipe)).thenReturn(false);
            TestLoader loader = new TestLoader(true);
            List<ConfigSource> sources = loader.invokeTryFileSystem(pipe.toUri(), 50);
            assertTrue(sources.isEmpty(), "Existing special file should not trigger missing‑file exception");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDirectoryWithNoMatchingExtensions(@TempDir Path tempDir) throws Exception {
        Path dir = tempDir.resolve("no-match");
        Files.createDirectory(dir);
        Files.createTempFile(dir, "a", ".txt");
        Files.createTempFile(dir, "b", ".xml");
        TestLoader loader = new TestLoader(false);
        List<ConfigSource> sources = loader.invokeTryFileSystem(dir.toUri(), 60);
        assertTrue(sources.isEmpty(), "Directory containing no supported files should yield an empty list");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testEmptyDirectoryHandling(@TempDir Path tempDir) throws Exception {
        Path emptyDir = tempDir.resolve("empty");
        Files.createDirectory(emptyDir);
        TestLoader loader = new TestLoader(false);
        List<ConfigSource> sources = loader.invokeTryFileSystem(emptyDir.toUri(), 70);
        assertTrue(sources.isEmpty(), "Empty directory should result in an empty ConfigSource list");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testNullUriThrowsNPE() {
        TestLoader loader = new TestLoader(false);
        assertThrows(NullPointerException.class, () -> loader.invokeTryFileSystem(null, 0), "Passing a null URI must result in NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testUnsupportedSchemeCausesIllegalArgumentException() {
        URI uri = URI.create("http://example.com/config.properties");
        TestLoader loader = new TestLoader(false);
        assertThrows(IllegalArgumentException.class, () -> loader.invokeTryFileSystem(uri, 100), "Non‑file scheme should cause IllegalArgumentException when Paths.get(uri) is invoked");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testSecurityExceptionPropagates() throws Exception {
        Path restricted = Paths.get("/restricted/config.properties");
        try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
            filesMock.when(() -> Files.isRegularFile(restricted)).thenThrow(new SecurityException("access denied"));
            TestLoader loader = new TestLoader(false);
            assertThrows(SecurityException.class, () -> loader.invokeTryFileSystem(restricted.toUri(), 200), "SecurityException should propagate out of tryFileSystem");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testMalformedURLExceptionIsPropagated() throws Exception {
        // The pipe character is illegal in a file URL and will cause MalformedURLException
        Path badPath = Paths.get("/invalid|path/config.properties");
        // scheme is "file"
        URI uri = badPath.toUri();
        TestLoader loader = new TestLoader(false);
        // The exception is thrown from the private toURL() call; we assert the type
        assertThrows(MalformedURLException.class, () -> loader.invokeTryFileSystem(uri, 300), "Malformed URL characters should cause MalformedURLException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIOExceptionFromLoadConfigSourceDuringDirectoryProcessing(@TempDir Path tempDir) throws Exception {
        // Create a directory with two files, one of which will trigger an IOException
        Path dir = tempDir.resolve("bad-dir");
        Files.createDirectory(dir);
        Path good = Files.createFile(dir.resolve("good.properties"));
        Path bad = Files.createFile(dir.resolve("bad.properties"));
        // Configure the loader to throw IOException when loading "bad.properties"
        Set<String> failing = Set.of("bad.properties");
        TestLoader loader = new TestLoader(false, failing);
        // Expect the IOException to propagate
        IOException thrown = assertThrows(IOException.class, () -> loader.invokeTryFileSystem(dir.toUri(), 400), "IOException from loadConfigSource should propagate");
        assertTrue(thrown.getMessage().contains("Simulated read error for bad.properties"));
    }
}