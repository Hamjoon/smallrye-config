package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.io.Writer;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertiesConfigSourceProvider_tryFileSystem_4_STest {

    // Subclass that makes the protected method accessible and provides a suitable constructor
    private static class TestableProvider extends PropertiesConfigSourceProvider {
        TestableProvider() {
            // The original constructor requires a name, a class loader and a flag indicating whether to
            // treat the source as optional. Supplying harmless defaults is sufficient for the test.
            super("", Thread.currentThread().getContextClassLoader(), false);
        }

        List<ConfigSource> invokeTryFileSystem(URI uri, int ordinal) {
            return super.tryFileSystem(uri, ordinal);
        }
    }

    @Test
    public void testTryFileSystem() throws IOException {
        // ----- 1. Existing properties file -------------------------------------------------
        // Create a temporary properties file with a single entry
        Path tempFile = Files.createTempFile("test", ".properties");
        try (Writer w = Files.newBufferedWriter(tempFile)) {
            w.write("my.key=myValue\n");
        }

        URI existingUri = tempFile.toUri();
        int expectedOrdinal = 123;

        TestableProvider provider = new TestableProvider();
        List<ConfigSource> result = provider.invokeTryFileSystem(existingUri, expectedOrdinal);

        // Verify that a ConfigSource is returned and contains the expected data
        assertThat("Result list should contain exactly one ConfigSource", result, hasSize(1));
        ConfigSource cs = result.get(0);
        assertThat(cs.getName(), containsString(tempFile.getFileName().toString()));
        assertThat(cs.getValue("my.key"), is("myValue"));
        assertThat(cs.getOrdinal(), is(expectedOrdinal));

        // ----- 2. Non‑existent file -------------------------------------------------------
        // Build a URI that points to a file that does not exist
        Path nonExistent = tempFile.getParent()
                .resolve("does-not-exist-" + System.nanoTime() + ".properties");
        URI missingUri = nonExistent.toUri();

        List<ConfigSource> missingResult = provider.invokeTryFileSystem(missingUri, 0);
        // Expect an empty list when the file cannot be found
        assertThat("Result list should be empty for a missing file", missingResult, is(empty()));

        // Clean up the temporary file
        Files.deleteIfExists(tempFile);
    }
}
