package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.Collections;
import java.util.List;

/**
 * Tests the protected {@code tryFileSystem(URI, int)} method of {@link AbstractLocationConfigSourceLoader}.
 * The test creates a temporary file with the expected extension, invokes the method and verifies that
 * the loader delegates to {@code loadConfigSources(Path, int)} with the correct arguments and returns
 * the list produced by that delegate.
 */
public class AbstractLocationConfigSourceLoader_tryFileSystem_6_STest {

    @Test
    public void testTryFileSystem() throws Exception {
        // Create a temporary file with the expected ".txt" extension
        Path tempFile = Files.createTempFile("config-test", ".txt");
        tempFile.toFile().deleteOnExit();

        // Concrete loader that records the arguments passed to loadConfigSources
        class TestLoader extends AbstractLocationConfigSourceLoader {
            Path receivedPath;
            int receivedOrdinal;
            final ConfigSource mockSource = org.mockito.Mockito.mock(ConfigSource.class);

            @Override
            protected String getFileExtension() {
                return "txt";
            }

            @Override
            protected List<ConfigSource> loadConfigSources(Path path, int ordinal) {
                this.receivedPath = path;
                this.receivedOrdinal = ordinal;
                return Collections.singletonList(mockSource);
            }
        }

        TestLoader loader = new TestLoader();

        // Invoke the method under test
        List<ConfigSource> result = loader.tryFileSystem(tempFile.toUri(), 42);

        // Verify that the delegate was called with the correct arguments
        assertEquals("Path passed to loadConfigSources should be the temporary file", tempFile, loader.receivedPath);
        assertEquals("Ordinal passed to loadConfigSources should be preserved", 42, loader.receivedOrdinal);

        // Verify that the result list contains exactly the mock ConfigSource returned by the delegate
        assertNotNull("Result should not be null", result);
        assertEquals("Result list size should be 1", 1, result.size());
        assertSame("Result should contain the ConfigSource returned by loadConfigSources", loader.mockSource, result.get(0));
    }
}
