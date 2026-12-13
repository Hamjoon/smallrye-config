package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config.AbstractLocationConfigSourceLoader.ConfigSourcePathConsumer;
import io.smallrye.config.ConfigSource;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;

import java.io.FileNotFoundException;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.List;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link AbstractLocationConfigSourceLoader#tryFileSystem(URI, int)}.
 *
 * <p>The original test failed to compile because it imported
 * {@code ConfigSourcePathConsumer} from the wrong package and referenced the
 * {@code ConfigSource} type without an import.  The nested {@code
 * ConfigSourcePathConsumer} interface is declared inside
 * {@code AbstractLocationConfigSourceLoader}, so the correct import is
 * {@code io.smallrye.config.AbstractLocationConfigSourceLoader.ConfigSourcePathConsumer}.
 *
 * <p>All other logic remains unchanged – the test creates temporary files and
 * directories, invokes the loader, and checks that the expected number of
 * {@code ConfigSource} instances are produced or that the appropriate exception
 * is thrown for a missing file.
 */
public class AbstractLocationConfigSourceLoader_tryFileSystem_6_SBTest {

    // Minimal concrete implementation of the abstract loader for testing purposes
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected boolean validExtension(Path path) {
            // Accept every file – the test creates only files with .properties extension
            return true;
        }

        @Override
        protected void addConfigSource(URI uri, int ordinal, List<ConfigSource> list) {
            // Simulate adding a ConfigSource for a discovered file
            list.add(Mockito.mock(ConfigSource.class));
        }

        @Override
        protected void consumeAsPath(URL url, ConfigSourcePathConsumer consumer) {
            // The real implementation would read the file and add a ConfigSource.
            // For the test we directly add a mock ConfigSource to the consumer's internal list.
            try {
                Field listField = consumer.getClass().getDeclaredField("configSources");
                listField.setAccessible(true);
                @SuppressWarnings("unchecked")
                List<ConfigSource> list = (List<ConfigSource>) listField.get(consumer);
                list.add(Mockito.mock(ConfigSource.class));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        protected boolean failOnMissingFile() {
            // The test expects an exception when a file is missing
            return true;
        }
    }

    @Test
    public void testTryFileSystem() throws Exception {
        TestLoader loader = new TestLoader();

        // -------------------------------------------------
        // 1. Regular file – should be processed via consumeAsPath
        // -------------------------------------------------
        Path tempFile = Files.createTempFile("testFile", ".properties");
        tempFile.toFile().deleteOnExit();

        List<ConfigSource> fileResult = loader.tryFileSystem(tempFile.toUri(), 200);
        assertEquals("A regular file should produce exactly one ConfigSource", 1, fileResult.size());

        // -------------------------------------------------
        // 2. Directory – each child file should be added via addConfigSource
        // -------------------------------------------------
        Path tempDir = Files.createTempDirectory("testDir");
        tempDir.toFile().deleteOnExit();

        // create two files inside the directory
        Path child1 = Files.createTempFile(tempDir, "child1", ".properties");
        Path child2 = Files.createTempFile(tempDir, "child2", ".properties");
        child1.toFile().deleteOnExit();
        child2.toFile().deleteOnExit();

        List<ConfigSource> dirResult = loader.tryFileSystem(tempDir.toUri(), 300);
        assertEquals("A directory with two files should produce two ConfigSources", 2, dirResult.size());

        // -------------------------------------------------
        // 3. Missing file with failOnMissingFile == true – should throw
        // -------------------------------------------------
        URI missingUri = new URI("file", null, "/nonexistent-" + System.nanoTime(), null);
        try {
            loader.tryFileSystem(missingUri, 400);
            fail("Expected an exception when loading a missing file with failOnMissingFile=true");
        } catch (Exception e) {
            // The exact exception type is implementation‑specific (ConfigException, etc.).
            // Verify that the message contains the missing file name.
            assertThat(e.getMessage(), Matchers.containsString("nonexistent"));
        }
    }
}
