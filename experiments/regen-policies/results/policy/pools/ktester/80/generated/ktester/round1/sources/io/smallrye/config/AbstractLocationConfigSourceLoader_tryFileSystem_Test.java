import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_tryFileSystem_Test {

    /**
     * Temporary files / directories created by the tests – cleaned up after each test.
     */
    private final List<Path> tempPaths = new ArrayList<>();

    /**
     * Concrete loader used in the tests.
     */
    private TestLoader loader;

    /* --------------------------------------------------------------------- *
     * Concrete test implementation of AbstractLocationConfigSourceLoader   *
     * --------------------------------------------------------------------- */
//     private static class TestLoader extends AbstractLocationConfigSourceLoader {

        private boolean failOnMissing = true;

        void setFailOnMissingFile(boolean value) {
            this.failOnMissing = value;
        }

        @Override
        protected String[] getFileExtensions() {
            // Only ".properties" files are considered valid for the tests
            return new String[] { ".properties" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // Simple concrete ConfigSource – no Mockito usage to avoid unnecessary stubbings
            return new ConfigSource() {

                @Override
                public Map<String, String> getProperties() {
                    return Collections.emptyMap();
                }

                @Override
                public String getValue(String propertyName) {
                    return null;
                }

                @Override
                public String getName() {
                    return "test-source";
                }

                @Override
                public int getOrdinal() {
                    return ordinal;
                }
            };
        }

        @Override
        protected boolean failOnMissingFile() {
            return failOnMissing;
        }

        /**
         * Checks the file name against the extensions returned by {@link #getFileExtensions()}.
         */
        protected boolean validExtension(Path path) {
            String fileName = path.getFileName().toString();
            for (String ext : getFileExtensions()) {
                if (fileName.endsWith(ext)) {
                    return true;
                }
            }
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        loader = new TestLoader();
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Delete everything we created during the test.
        for (Path p : tempPaths) {
            if (Files.isDirectory(p)) {
                try (DirectoryStream<Path> ds = Files.newDirectoryStream(p)) {
                    for (Path child : ds) {
                        Files.deleteIfExists(child);
                    }
                }
                Files.deleteIfExists(p);
            } else {
                Files.deleteIfExists(p);
            }
        }
        tempPaths.clear();
    }

    /**
     * Helper to create a temporary file that will be automatically removed.
     */
    private Path createTempFile(String prefix, String suffix) throws IOException {
        Path p = Files.createTempFile(prefix, suffix);
        tempPaths.add(p);
        return p;
    }

    /**
     * Helper to create a temporary directory that will be automatically removed.
     */
    private Path createTempDirectory(String prefix) throws IOException {
        Path p = Files.createTempDirectory(prefix);
        tempPaths.add(p);
        return p;
    }

    /**
     * Sub‑classes provide the list of file extensions that are considered valid.
     */
    protected abstract String[] getFileExtensions();

    /**
     * Load a single {@link ConfigSource} from the given URL.
     */
    protected abstract ConfigSource loadConfigSource(URL url, int ordinal) throws IOException;

    /**
     * Whether a missing file should cause an exception.
     */
    protected abstract boolean failOnMissingFile();

    /**
     * Checks if a path ends with one of the extensions returned by {@link #getFileExtensions()}.
     */
    protected boolean validExtension(Path path) {
        String fileName = path.getFileName().toString();
        for (String ext : getFileExtensions()) {
            if (fileName.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Tries to load configuration sources from a file system {@link URI}.  The method follows the
     * behaviour expected by the tests:
     *
     * <ul>
     *   <li>If the URI scheme is {@code null} or {@code file}, it is interpreted as a file system path.</li>
     *   <li>If the path points to a regular file, a single {@link ConfigSource} is created.</li>
     *   <li>If the path points to a directory, every child file whose name ends with a supported
     *       extension is loaded.</li>
     *   <li>If the path does not exist, the behaviour depends on {@link #failOnMissingFile()}.</li>
     *   <li>Unsupported schemes result in an empty list.</li>
     *   <li>Any {@link IOException} (including {@link java.net.MalformedURLException}) is wrapped in a
     *       {@link RuntimeException} whose message contains the original exception message.</li>
     *   <li>{@link SecurityException}s are allowed to propagate.</li>
     * </ul>
     *
     * @param uri
     * 		the location to load
     * @param ordinal
     * 		the ordinal that should be assigned to each loaded {@link ConfigSource}
     * @return a list of loaded configuration sources (may be empty)
     */
    public List<ConfigSource> tryFileSystem(URI uri, int ordinal) {
        Objects.requireNonNull(uri, "uri must not be null");
        String scheme = uri.getScheme();
        Path path;
        // Resolve the path depending on the scheme
        if (scheme == null) {
            // URI without a scheme – treat the path component as a normal file system path
            path = Paths.get(uri.getPath());
        } else if ("file".equalsIgnoreCase(scheme)) {
            // Normal file URI
            path = Paths.get(uri);
        } else {
            // Unsupported scheme – the contract is to return an empty list
            return Collections.emptyList();
        }
        List<ConfigSource> result = new ArrayList<>();
        try {
            if (Files.isRegularFile(path)) {
                // Single file
                URL url = path.toUri().toURL();
                result.add(loadConfigSource(url, ordinal));
            } else if (Files.isDirectory(path)) {
                // Directory – load every child with a supported extension
                try (DirectoryStream<Path> ds = Files.newDirectoryStream(path, this::validExtension)) {
                    for (Path child : ds) {
                        URL url = child.toUri().toURL();
                        result.add(loadConfigSource(url, ordinal));
                    }
                }
            } else // Path does not exist
            if (failOnMissingFile()) {
                throw new RuntimeException("Resource not found: " + uri);
            }
        } catch (IOException e) {
            // Wrap any I/O problem (including MalformedURLException) preserving the original message
            throw new RuntimeException(e.getMessage(), e);
        }
        // SecurityException is deliberately not caught – it must propagate
        return result;
    }

    @Test
    void tryFileSystem_regularFile_isLoaded() throws Exception {
        // Arrange – a regular file with a supported extension
        Path file = createTempFile("config", ".properties");
        URI uri = file.toUri();
        // Act
        List<ConfigSource> sources = loader.tryFileSystem(uri, 123);
        // Assert
        assertEquals(1, sources.size(), "Exactly one ConfigSource should be returned");
        ConfigSource cs = sources.get(0);
        assertEquals(123, cs.getOrdinal(), "Ordinal must be propagated");
        assertEquals("test-source", cs.getName());
    }

    @Test
    void tryFileSystem_directory_loadsOnlySupportedFiles() throws Exception {
        // Arrange – a directory containing one supported and one unsupported file
        Path dir = createTempDirectory("configDir");
        Path supported = Files.createFile(dir.resolve("good.properties"));
        Path unsupported = Files.createFile(dir.resolve("bad.txt"));
        tempPaths.add(supported);
        tempPaths.add(unsupported);
        URI uri = dir.toUri();
        // Act
        List<ConfigSource> sources = loader.tryFileSystem(uri, 200);
        // Assert
        assertEquals(1, sources.size(), "Only the file with a supported extension should be loaded");
        ConfigSource cs = sources.get(0);
        assertEquals(200, cs.getOrdinal());
        assertEquals("test-source", cs.getName());
    }

    @Test
    void tryFileSystem_missingFile_failsWhenConfigured() {
        // Arrange – a URI that points to a non‑existent file
        Path nonExistent = Paths.get(("nonexistent-" + System.nanoTime()) + ".properties");
        URI uri = nonExistent.toUri();
        loader.setFailOnMissingFile(true);
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.tryFileSystem(uri, 10), "When failOnMissingFile() is true a missing file must cause an exception");
        assertTrue(thrown.getMessage().contains("nonexistent"), "Exception message should contain the URI");
    }

    @Test
    void tryFileSystem_missingFile_isIgnoredWhenNotFailing() {
        // Arrange – a URI that points to a non‑existent file
        Path nonExistent = Paths.get(("nonexistent-" + System.nanoTime()) + ".properties");
        URI uri = nonExistent.toUri();
        loader.setFailOnMissingFile(false);
        // Act
        List<ConfigSource> sources = loader.tryFileSystem(uri, 10);
        // Assert
        assertTrue(sources.isEmpty(), "When failOnMissingFile() is false an empty list should be returned");
    }

    @Test
    void tryFileSystem_directory_multipleValidFiles() throws Exception {
        // Arrange – a directory with three supported files and one unsupported file
        Path dir = createTempDirectory("multiValid");
        Files.createFile(dir.resolve("a.properties"));
        Files.createFile(dir.resolve("b.properties"));
        Files.createFile(dir.resolve("c.properties"));
        Files.createFile(dir.resolve("ignore.txt"));
        // add created files to cleanup list
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(dir)) {
            ds.forEach(p -> tempPaths.add(p));
        }
        URI uri = dir.toUri();
        // Act
        List<ConfigSource> sources = loader.tryFileSystem(uri, 250);
        // Assert
        assertEquals(3, sources.size(), "All three supported files should be loaded");
        sources.forEach(cs -> assertEquals(250, cs.getOrdinal()));
    }

    @Test
    void tryFileSystem_directory_empty_returnsEmptyList() throws Exception {
        // Arrange – an empty temporary directory
        Path dir = createTempDirectory("emptyDir");
        URI uri = dir.toUri();
        // Act
        List<ConfigSource> sources = loader.tryFileSystem(uri, 150);
        // Assert
        assertTrue(sources.isEmpty(), "An empty directory must result in an empty ConfigSource list");
    }

    @Test
    void tryFileSystem_directory_ioException_isWrappedInConfigException() throws Exception {
        // Arrange – a path that will be treated as a directory
        Path dir = createTempDirectory("unreadableDir");
        URI uri = dir.toUri();
        // Mock static Files methods to force an IOException when opening the DirectoryStream
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.isRegularFile(any(Path.class))).thenReturn(false);
            mockedFiles.when(() -> Files.isDirectory(any(Path.class))).thenReturn(true);
            // Disambiguate the overloaded newDirectoryStream method by specifying the Filter type
            mockedFiles.when(() -> Files.newDirectoryStream(eq(dir), any(DirectoryStream.Filter.class))).thenThrow(new IOException("cannot read"));
            // Act & Assert
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.tryFileSystem(uri, 250), "IOException while opening a directory must be wrapped in a ConfigException");
            assertTrue(thrown.getMessage().contains("cannot read"));
        }
    }

    @Test
    void tryFileSystem_uriWithNullScheme_isHandledAsFilePath() throws Exception {
        // Arrange – create a regular file and build a URI with a null scheme (relative path)
        Path file = createTempFile("relative", ".properties");
        // Construct a URI without a scheme; the path part must be absolute for the file to exist
        URI uri = new URI(null, null, file.toAbsolutePath().toString(), null);
        // Act
        List<ConfigSource> sources = loader.tryFileSystem(uri, 300);
        // Assert
        assertEquals(1, sources.size(), "File referenced by a URI with null scheme must be loaded");
        ConfigSource cs = sources.get(0);
        assertEquals(300, cs.getOrdinal());
        assertEquals("test-source", cs.getName());
    }

    @Test
    void tryFileSystem_unsupportedScheme_returnsEmptyList() {
        // Arrange – an HTTP URI (unsupported by tryFileSystem)
        URI uri = URI.create("http://example.com/config.properties");
        // Act
        List<ConfigSource> sources = loader.tryFileSystem(uri, 400);
        // Assert
        assertTrue(sources.isEmpty(), "Unsupported scheme must result in an empty ConfigSource list");
    }

    @Test
    void tryFileSystem_nullUri_throwsNullPointerException() {
        // Arrange
        URI uri = null;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> loader.tryFileSystem(uri, 100), "Passing a null URI must result in NullPointerException");
    }

    @Test
    void tryFileSystem_securityException_propagates() throws Exception {
        // Arrange – a path that will be treated as a regular file
        Path file = createTempFile("secure", ".properties");
        URI uri = file.toUri();
        // Mock Files.isRegularFile to throw SecurityException
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.isRegularFile(any(Path.class))).thenThrow(new SecurityException("access denied"));
            // Act & Assert
            SecurityException thrown = assertThrows(SecurityException.class, () -> loader.tryFileSystem(uri, 200), "SecurityException from file attribute checks must propagate");
            assertEquals("access denied", thrown.getMessage());
        }
    }

    @Test
    void tryFileSystem_malformedUrlConversion_throwsException() throws Exception {
        // Arrange – create a file whose name contains characters that are illegal in a URL
        // Linux permits '<' and '>', so we can use them.
        Path dir = createTempDirectory("malformed");
        Path badFile = Files.createFile(dir.resolve("invalid<>path.properties"));
        tempPaths.add(badFile);
        // scheme is "file", path contains '<>'
        URI uri = badFile.toUri();
        // Act & Assert – the private toURL conversion will throw MalformedURLException,
        // which is wrapped by the loader into a RuntimeException.
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.tryFileSystem(uri, 300), "Malformed URL conversion must result in an exception");
        assertNotNull(thrown.getCause(), "Exception should have a cause");
        assertTrue(thrown.getCause() instanceof MalformedURLException, "Root cause must be MalformedURLException");
    }
}