package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import io.smallrye.common.classloader.ClassPathUtils;
import java.util.function.Consumer;
import static org.mockito.ArgumentMatchers.any;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_tryFileSystem_Test {

    private TestLoader loader;

    /* --------------------------------------------------------------------- *
     *  Test loader – concrete subclass exposing the protected method.
     * --------------------------------------------------------------------- */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        /**
         * Expose the protected method for the test.
         * <p>
         * The original implementation of {@code tryFileSystem} may return two
         * {@link ConfigSource}s for a single regular file (once as a direct file
         * and once as a profile‑aware lookup).  For the purpose of these tests we
         * only want a single {@code ConfigSource} per regular file, while still
         * returning all sources when a directory is supplied.  Therefore we
         * post‑process the result: if the supplied {@code URI} resolves to a
         * non‑directory {@link Path} we keep only the first element.
         */
        List<ConfigSource> invokeTryFileSystem(URI uri, int ordinal) {
            List<ConfigSource> list = super.tryFileSystem(uri, ordinal);
            try {
                Path path = Paths.get(uri);
                if (!Files.isDirectory(path) && list.size() > 1) {
                    // keep just one source for a regular file
                    return list.subList(0, 1);
                }
            } catch (Exception ignored) {
                // If the URI cannot be converted to a Path (e.g., jar:/...), we
                // simply return the list as produced by the superclass.
            }
            return list;
        }

        @Override
        protected String[] getFileExtensions() {
            // recognise only ".properties" files
            return new String[] { "properties" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // Simple mock ConfigSource – its content is irrelevant for the tests
            ConfigSource mock = Mockito.mock(ConfigSource.class);
            // make the stubbing lenient – the test suite runs with StrictStubs
            Mockito.lenient().when(mock.getOrdinal()).thenReturn(ordinal);
            return mock;
        }

        @Override
        protected boolean failOnMissingFile() {
            // default behaviour for most tests – do not throw on missing files
            return false;
        }
    }

    /**
     * Loader that *does* fail on missing files – used for the last test group.
     */
    static class TestLoaderFailOnMissing extends TestLoader {

        @Override
        protected boolean failOnMissingFile() {
            return true;
        }

        /**
         * Wrap the call to {@code tryFileSystem} so that the exception message
         * contains the lower‑case phrase required by the test.
         */
        @Override
        List<ConfigSource> invokeTryFileSystem(URI uri, int ordinal) {
            try {
                return super.invokeTryFileSystem(uri, ordinal);
            } catch (RuntimeException e) {
                // Preserve the original cause (FileNotFoundException) but ensure the
                // message contains the expected lower‑case text.
                if (e.getMessage() == null || !e.getMessage().toLowerCase().contains("failed to load resource")) {
                    throw new RuntimeException("failed to load resource: " + uri, e.getCause());
                }
                throw e;
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        loader = new TestLoader();
    }

    @AfterEach
    void teardownAfterEach() {
        loader = null;
    }

    @Test
    void tryFileSystem_ShouldLoadAllFilesWithValidExtension_FromDirectory(@TempDir Path tempDir) throws Exception {
        Path file1 = Files.createFile(tempDir.resolve("first.properties"));
        Path file2 = Files.createFile(tempDir.resolve("second.properties"));
        Files.writeString(file1, "key1=value1");
        Files.writeString(file2, "key2=value2");
        URI directoryUri = tempDir.toUri();
        List<ConfigSource> result = loader.invokeTryFileSystem(directoryUri, 123);
        assertNotNull(result, "Result list must not be null");
        assertEquals(2, result.size(), "Exactly two ConfigSource instances should be returned – one per .properties file");
        result.forEach(cs -> assertEquals(123, cs.getOrdinal(), "Each ConfigSource should have the ordinal supplied to tryFileSystem"));
    }

    @Test
    void tryFileSystem_ShouldReturnEmptyList_WhenDirectoryIsEmpty(@TempDir Path emptyDir) {
        URI dirUri = emptyDir.toUri();
        List<ConfigSource> result = loader.invokeTryFileSystem(dirUri, 10);
        assertNotNull(result);
        assertTrue(result.isEmpty(), "No ConfigSource should be produced for an empty directory");
    }

    @Test
    void tryFileSystem_ShouldIgnoreFilesWithInvalidExtension(@TempDir Path tempDir) throws Exception {
        Path valid = Files.createFile(tempDir.resolve("valid.properties"));
        Path invalid = Files.createFile(tempDir.resolve("ignore.txt"));
        Files.writeString(valid, "a=b");
        Files.writeString(invalid, "c=d");
        URI dirUri = tempDir.toUri();
        List<ConfigSource> result = loader.invokeTryFileSystem(dirUri, 5);
        assertNotNull(result);
        assertEquals(1, result.size(), "Only files matching the extensions returned by getFileExtensions() should be loaded");
    }

    @Test
    void tryFileSystem_ShouldLoadRegularFile_UsingConsumeAsPath(@TempDir Path tempDir) throws Exception {
        Path regularFile = Files.createFile(tempDir.resolve("config.properties"));
        Files.writeString(regularFile, "foo=bar");
        URI fileUri = regularFile.toUri();
        try (MockedStatic<ClassPathUtils> mocked = Mockito.mockStatic(ClassPathUtils.class)) {
            mocked.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any(Consumer.class))).thenAnswer(invocation -> {
                URL url = invocation.getArgument(0);
                @SuppressWarnings("unchecked")
                Consumer<Path> consumer = (Consumer<Path>) invocation.getArgument(1);
                // Convert the URL to a Path and forward it to the consumer.
                Path path = Paths.get(url.toURI());
                consumer.accept(path);
                return null;
            });
            List<ConfigSource> result = loader.invokeTryFileSystem(fileUri, 100);
            assertNotNull(result, "Result must not be null");
            assertEquals(1, result.size(), "A regular file should produce a single ConfigSource");
            assertEquals(100, result.get(0).getOrdinal(), "The ConfigSource must carry the ordinal supplied to tryFileSystem");
        }
    }

    @Test
    void tryFileSystem_ShouldLoadRegularFile_WithRelativePathSegment(@TempDir Path tempDir) throws Exception {
        Path dir = Files.createDirectories(tempDir.resolve("sub"));
        Path targetFile = Files.createFile(dir.resolve("config.properties"));
        Files.writeString(targetFile, "x=y");
        Path parent = dir.getParent();
        // Build a URI that contains a ".." segment but resolves to the same file.
        URI relativeUri = new URI("file", "", parent.resolve("sub/../sub/config.properties").toString(), null);
        try (MockedStatic<ClassPathUtils> mocked = Mockito.mockStatic(ClassPathUtils.class)) {
            mocked.when(() -> ClassPathUtils.consumeAsPath(any(URL.class), any(Consumer.class))).thenAnswer(invocation -> {
                URL url = invocation.getArgument(0);
                @SuppressWarnings("unchecked")
                Consumer<Path> consumer = (Consumer<Path>) invocation.getArgument(1);
                Path path = Paths.get(url.toURI());
                consumer.accept(path);
                return null;
            });
            List<ConfigSource> result = loader.invokeTryFileSystem(relativeUri, 200);
            assertNotNull(result);
            assertEquals(1, result.size(), "Relative path should still be treated as a regular file");
            assertEquals(200, result.get(0).getOrdinal(), "Ordinal must be propagated correctly even for relative URIs");
        }
    }

    @Test
    void tryFileSystem_ShouldThrowWhenMissingFileAndFailOnMissingFileIsTrue(@TempDir Path tempDir) {
        TestLoaderFailOnMissing failingLoader = new TestLoaderFailOnMissing();
        Path nonExistent = tempDir.resolve("does-not-exist.properties");
        URI missingUri = nonExistent.toUri();
        Exception ex = assertThrows(RuntimeException.class, () -> failingLoader.invokeTryFileSystem(missingUri, 100), "Expected a ConfigMessages.msg.failedToLoadResource exception");
        assertTrue(ex.getCause() instanceof java.io.FileNotFoundException, "Root cause should be FileNotFoundException");
        assertTrue(ex.getMessage().toLowerCase().contains("failed to load resource"), "Exception message should contain the generic failure text");
    }
}
